package com.roadresq.servicerequest.service.impl;

import com.roadresq.servicerequest.billing.BillCalculator;
import com.roadresq.servicerequest.client.IProviderClient;
import com.roadresq.servicerequest.client.ProviderProfileDto;
import com.roadresq.servicerequest.common.ApiResponse;
import com.roadresq.servicerequest.common.Constants;
import com.roadresq.servicerequest.dto.CompleteRequestDto;
import com.roadresq.servicerequest.dto.NearbyRequestDto;
import com.roadresq.servicerequest.dto.ServiceRequestFilterDto;
import com.roadresq.servicerequest.dto.ServiceRequestIdDto;
import com.roadresq.servicerequest.dto.UpdateProgressRequestDto;
import com.roadresq.servicerequest.entity.RequestBill;
import com.roadresq.servicerequest.entity.RequestStatus;
import com.roadresq.servicerequest.entity.ServiceRequest;
import com.roadresq.servicerequest.exception.BadRequestException;
import com.roadresq.servicerequest.exception.ConflictException;
import com.roadresq.servicerequest.exception.ForbiddenException;
import com.roadresq.servicerequest.exception.ResourceNotFoundException;
import com.roadresq.servicerequest.mapper.BillMapper;
import com.roadresq.servicerequest.mapper.ServiceRequestMapper;
import com.roadresq.servicerequest.repository.RequestBillRepository;
import com.roadresq.servicerequest.repository.ServiceRequestRepository;
import com.roadresq.servicerequest.security.SecurityUtils;
import com.roadresq.servicerequest.service.IProviderRequestService;
import com.roadresq.servicerequest.util.GeoUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Most methods are not @Transactional: they call provider-service over HTTP first, and we do not
 * want a database transaction open while waiting. The state changes are single conditional UPDATE
 * statements in the repository, each running in its own short transaction.
 * completeRequest() is the exception: it has no remote call, and it must change the status and
 * create the bill together or not at all.
 */
@Slf4j
@Service
public class ProviderRequestServiceImpl implements IProviderRequestService {

	private static final String NOT_FOUND = "Request not found";
	private static final String TAKEN = "Sorry, this request was just taken by another provider or cancelled";

	/** A provider can work on only one request at a time. */
	private static final List<RequestStatus> ACTIVE_JOB_STATUSES = List.of(
			RequestStatus.ASSIGNED, RequestStatus.ON_THE_WAY, RequestStatus.IN_PROGRESS);

	@Autowired
	private ServiceRequestRepository serviceRequestRepository;

	@Autowired
	private RequestBillRepository requestBillRepository;

	@Autowired
	private IProviderClient iProviderClient;

	@Autowired
	private ServiceRequestMapper serviceRequestMapper;

	@Autowired
	private BillCalculator billCalculator;

	@Autowired
	private BillMapper billMapper;

	/** A provider whose last location update is older than this is treated as not nearby. */
	@Value("${matching.max-location-age-minutes:30}")
	private long maxLocationAgeMinutes;

	@Override
	public ApiResponse<Object> getNearbyRequests() {
		log.info("ProviderRequestServiceImpl : Inside getNearbyRequests()");
		Long providerId = SecurityUtils.currentUserId();

		ProviderProfileDto profile = iProviderClient.getMyProfile();
		ensureProviderReady(profile);

		if (serviceRequestRepository.existsByProviderIdAndStatusIn(providerId, ACTIVE_JOB_STATUSES)) {
			return success("You already have an active job. Finish it to see new requests", List.of());
		}
		if (profile.getServiceTypeIds() == null || profile.getServiceTypeIds().isEmpty()) {
			return success("Select at least one service to see requests", List.of());
		}

		List<NearbyRequestDto> nearby = findNearbyRequests(providerId, profile);
		String message = nearby.isEmpty()
				? "No open requests for your services within " + profile.getServiceRadiusKm() + " km right now"
				: "Nearby requests fetched successfully";
		return success(message, nearby);
	}

	@Override
	public ApiResponse<Object> acceptRequest(ServiceRequestIdDto data) {
		log.info("ProviderRequestServiceImpl : Inside acceptRequest()");
		Long providerId = SecurityUtils.currentUserId();

		ProviderProfileDto profile = iProviderClient.getMyProfile();
		ensureProviderReady(profile);

		if (serviceRequestRepository.existsByProviderIdAndStatusIn(providerId, ACTIVE_JOB_STATUSES)) {
			throw new ConflictException("You already have an active job. Finish it before accepting another one");
		}

		ServiceRequest request = serviceRequestRepository.findById(data.getId())
				.orElseThrow(() -> new ResourceNotFoundException(NOT_FOUND));
		if (request.getStatus() != RequestStatus.SEARCHING) {
			throw new ConflictException(TAKEN);
		}

		List<Long> offered = profile.getServiceTypeIds();
		double distance = GeoUtils.distanceKm(
				profile.getLatitude(), profile.getLongitude(), request.getLatitude(), request.getLongitude());
		if (offered == null || !offered.contains(request.getServiceTypeId())
				|| distance > profile.getServiceRadiusKm()) {
			throw new BadRequestException("This request is not available to you (service or area does not match)");
		}

		// The decisive step: only one provider can turn SEARCHING into ASSIGNED.
		int updated = serviceRequestRepository.assignIfSearching(
				request.getId(), providerId, RequestStatus.ASSIGNED, RequestStatus.SEARCHING,
				Math.round(distance * 100.0) / 100.0, LocalDateTime.now());
		if (updated == 0) {
			throw new ConflictException(TAKEN);
		}

		ServiceRequest assigned = serviceRequestRepository.findById(request.getId())
				.orElseThrow(() -> new ResourceNotFoundException(NOT_FOUND));
		return success("Request accepted. Head to the customer's location", serviceRequestMapper.toResponseDto(assigned));
	}

	@Override
	public ApiResponse<Object> getMyJobs(ServiceRequestFilterDto data) {
		log.info("ProviderRequestServiceImpl : Inside getMyJobs()");
		Long providerId = SecurityUtils.currentUserId();

		RequestStatus status = (data == null) ? null : data.getStatus();
		List<ServiceRequest> jobs = (status == null)
				? serviceRequestRepository.findByProviderIdOrderByCreatedAtDesc(providerId)
				: serviceRequestRepository.findByProviderIdAndStatusOrderByCreatedAtDesc(providerId, status);

		return success("Jobs fetched successfully", jobs.stream().map(serviceRequestMapper::toResponseDto).toList());
	}

	@Override
	public ApiResponse<Object> updateProgress(UpdateProgressRequestDto data) {
		log.info("ProviderRequestServiceImpl : Inside updateProgress()");
		Long providerId = SecurityUtils.currentUserId();
		RequestStatus target = data.getStatus();

		RequestStatus expected;
		if (target == RequestStatus.ON_THE_WAY) {
			expected = RequestStatus.ASSIGNED;
		} else if (target == RequestStatus.IN_PROGRESS) {
			expected = RequestStatus.ON_THE_WAY;
		} else {
			throw new BadRequestException("Status can only be set to ON_THE_WAY or IN_PROGRESS");
		}

		int updated = serviceRequestRepository.moveStatus(data.getId(), providerId, expected, target, LocalDateTime.now());
		if (updated == 0) {
			throw whyNotChanged(data.getId(), providerId, "Cannot change status from %s to " + target);
		}

		ServiceRequest request = serviceRequestRepository.findById(data.getId())
				.orElseThrow(() -> new ResourceNotFoundException(NOT_FOUND));
		return success("Status updated to " + target, serviceRequestMapper.toResponseDto(request));
	}

	@Override
	@Transactional
	public ApiResponse<Object> completeRequest(CompleteRequestDto data) {
		log.info("ProviderRequestServiceImpl : Inside completeRequest()");
		Long providerId = SecurityUtils.currentUserId();

		BigDecimal extraCharges = data.getExtraCharges() == null ? BigDecimal.ZERO : data.getExtraCharges();
		String notes = ServiceRequestMapper.trimOrNull(data.getNotes());
		if (extraCharges.signum() > 0 && notes == null) {
			throw new BadRequestException("Add a note explaining the extra charges");
		}

		int updated = serviceRequestRepository.completeIfInProgress(
				data.getId(), providerId, RequestStatus.IN_PROGRESS, RequestStatus.COMPLETED, LocalDateTime.now());
		if (updated == 0) {
			throw whyNotChanged(data.getId(), providerId, "Only work that is IN_PROGRESS can be completed (it is %s)");
		}

		ServiceRequest request = serviceRequestRepository.findById(data.getId())
				.orElseThrow(() -> new ResourceNotFoundException(NOT_FOUND));
		RequestBill bill = requestBillRepository.save(billCalculator.calculate(request, extraCharges, notes));

		return success("Job completed. The bill has been sent to the customer",
				billMapper.toBillDto(bill, request.getDetails()));
	}

	// ---------- matching rules ----------

	/** Is this provider allowed to look for / accept requests right now? */
	private void ensureProviderReady(ProviderProfileDto profile) {
		if (!"APPROVED".equals(profile.getApprovalStatus())) {
			throw new ForbiddenException("Your account is not approved yet");
		}
		if (!profile.isAvailable()) {
			throw new BadRequestException("Go available before looking for requests");
		}
		if (profile.getLatitude() == null || profile.getLongitude() == null || profile.getLastLocationUpdate() == null) {
			throw new BadRequestException("Update your location before looking for requests");
		}
		if (profile.getLastLocationUpdate().isBefore(LocalDateTime.now().minusMinutes(maxLocationAgeMinutes))) {
			throw new BadRequestException("Your location is out of date. Update your location and try again");
		}
	}

	private List<NearbyRequestDto> findNearbyRequests(Long providerId, ProviderProfileDto profile) {
		double lat = profile.getLatitude();
		double lng = profile.getLongitude();
		double radiusKm = profile.getServiceRadiusKm();

		// 1) cheap filter in the database: right service, inside a square around the provider
		GeoUtils.BoundingBox box = GeoUtils.boundingBox(lat, lng, radiusKm);
		List<ServiceRequest> candidates = serviceRequestRepository.findOpenRequestsInArea(
				RequestStatus.SEARCHING, profile.getServiceTypeIds(),
				box.minLat(), box.maxLat(), box.minLng(), box.maxLng());

		// 2) exact check: really inside the circle (radius), then nearest first
		List<NearbyRequestDto> result = new ArrayList<>();
		for (ServiceRequest candidate : candidates) {
			double distance = GeoUtils.distanceKm(lat, lng, candidate.getLatitude(), candidate.getLongitude());
			if (distance <= radiusKm) {
				result.add(serviceRequestMapper.toNearbyDto(candidate, distance));
			}
		}
		result.sort(Comparator.comparingDouble(NearbyRequestDto::getDistanceKm));

		log.info("Nearby search: providerId={}, services={}, radiusKm={}, openRequestsInArea={}, matched={}",
				providerId, profile.getServiceTypeIds(), radiusKm, candidates.size(), result.size());
		return result;
	}

	// ---------- helpers ----------

	/**
	 * A conditional update changed nothing. Work out why, so the provider gets a useful message.
	 * messageTemplate has one %s, which is replaced with the request's current status.
	 */
	private RuntimeException whyNotChanged(Long requestId, Long providerId, String messageTemplate) {
		ServiceRequest request = serviceRequestRepository.findById(requestId)
				.filter(r -> providerId.equals(r.getProviderId()))
				.orElse(null);
		if (request == null) {
			return new ResourceNotFoundException(NOT_FOUND);
		}
		if (request.getStatus() == RequestStatus.CANCELLED) {
			return new ConflictException("The customer cancelled this request");
		}
		return new BadRequestException(String.format(messageTemplate, request.getStatus()));
	}

	private ApiResponse<Object> success(String message, Object data) {
		return ApiResponse.builder()
				.message(message)
				.status(Constants.SUCCESS)
				.statusCode(HttpStatus.OK.value())
				.success(true)
				.data(data)
				.build();
	}
}
