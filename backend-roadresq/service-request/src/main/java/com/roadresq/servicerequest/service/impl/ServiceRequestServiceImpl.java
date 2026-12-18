package com.roadresq.servicerequest.service.impl;

import com.roadresq.servicerequest.client.ICatalogueClient;
import com.roadresq.servicerequest.client.ServiceTypeDto;
import com.roadresq.servicerequest.common.ApiResponse;
import com.roadresq.servicerequest.common.Constants;
import com.roadresq.servicerequest.dto.CancelServiceRequestDto;
import com.roadresq.servicerequest.dto.CreateServiceRequestDto;
import com.roadresq.servicerequest.dto.ProviderIdsRequestDto;
import com.roadresq.servicerequest.dto.ServiceRequestFilterDto;
import com.roadresq.servicerequest.dto.ServiceRequestIdDto;
import com.roadresq.servicerequest.entity.RequestBill;
import com.roadresq.servicerequest.entity.RequestStatus;
import com.roadresq.servicerequest.entity.ServiceRequest;
import com.roadresq.servicerequest.exception.BadRequestException;
import com.roadresq.servicerequest.exception.DuplicateResourceException;
import com.roadresq.servicerequest.exception.ResourceNotFoundException;
import com.roadresq.servicerequest.mapper.BillMapper;
import com.roadresq.servicerequest.mapper.ServiceRequestMapper;
import com.roadresq.servicerequest.repository.RequestBillRepository;
import com.roadresq.servicerequest.repository.ServiceRequestRepository;
import com.roadresq.servicerequest.security.SecurityUtils;
import com.roadresq.servicerequest.service.IServiceRequestService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
public class ServiceRequestServiceImpl implements IServiceRequestService {

	private static final String NOT_FOUND = "Request not found";

	/** A customer may have only one of these at a time. */
	private static final List<RequestStatus> ACTIVE_STATUSES = List.of(
			RequestStatus.SEARCHING, RequestStatus.ASSIGNED, RequestStatus.ON_THE_WAY, RequestStatus.IN_PROGRESS);

	/** Cancelling is allowed until the work starts. */
	private static final List<RequestStatus> CANCELLABLE_STATUSES = List.of(
			RequestStatus.SEARCHING, RequestStatus.ASSIGNED, RequestStatus.ON_THE_WAY);

	@Autowired
	private ServiceRequestRepository serviceRequestRepository;

	@Autowired
	private ICatalogueClient iCatalogueClient;

	@Autowired
	private ServiceRequestMapper serviceRequestMapper;

	@Autowired
	private RequestBillRepository requestBillRepository;

	@Autowired
	private BillMapper billMapper;

	/**
	 * Not @Transactional on purpose: it makes an HTTP call to catalogue-service,
	 * and we do not want to hold a database transaction open while waiting for it.
	 * The single save() (request + details) runs in its own transaction.
	 */
	@Override
	public ApiResponse<Object> createRequest(CreateServiceRequestDto data) {
		log.info("ServiceRequestServiceImpl : Inside createRequest()");
		Long customerId = SecurityUtils.currentUserId();

		if (serviceRequestRepository.existsByCustomerIdAndStatusIn(customerId, ACTIVE_STATUSES)) {
			throw new DuplicateResourceException(
					"You already have an active request. Cancel it or wait until it is completed");
		}

		ServiceTypeDto service = iCatalogueClient.getServiceById(data.getServiceTypeId());
		if (!service.isActive()) {
			throw new BadRequestException("Selected service is currently not available");
		}
		String vehicleType = data.getVehicle().getVehicleType().name();
		if (!service.getVehicleType().equals(vehicleType)) {
			throw new BadRequestException("Selected service is not available for " + vehicleType);
		}

		ServiceRequest request = serviceRequestRepository.save(
				serviceRequestMapper.toEntity(customerId, data, service));

		return ApiResponse.builder()
				.message("Request created. Searching for nearby providers")
				.status(Constants.SUCCESS)
				.statusCode(HttpStatus.CREATED.value())
				.success(true)
				.data(serviceRequestMapper.toResponseDto(request))
				.build();
	}

	@Override
	@Transactional(readOnly = true)
	public ApiResponse<Object> getRequestById(ServiceRequestIdDto data) {
		log.info("ServiceRequestServiceImpl : Inside getRequestById()");
		Long customerId = SecurityUtils.currentUserId();

		ServiceRequest request = serviceRequestRepository.findByIdAndCustomerId(data.getId(), customerId)
				.orElseThrow(() -> new ResourceNotFoundException(NOT_FOUND));

		return ApiResponse.builder()
				.message("Request fetched successfully")
				.status(Constants.SUCCESS)
				.statusCode(HttpStatus.OK.value())
				.success(true)
				.data(serviceRequestMapper.toResponseDto(request))
				.build();
	}

	@Override
	@Transactional(readOnly = true)
	public ApiResponse<Object> getMyRequests(ServiceRequestFilterDto data) {
		log.info("ServiceRequestServiceImpl : Inside getMyRequests()");
		Long customerId = SecurityUtils.currentUserId();

		RequestStatus status = (data == null) ? null : data.getStatus();
		List<ServiceRequest> requests = (status == null)
				? serviceRequestRepository.findByCustomerIdOrderByCreatedAtDesc(customerId)
				: serviceRequestRepository.findByCustomerIdAndStatusOrderByCreatedAtDesc(customerId, status);

		return ApiResponse.builder()
				.message("Requests fetched successfully")
				.status(Constants.SUCCESS)
				.statusCode(HttpStatus.OK.value())
				.success(true)
				.data(requests.stream().map(serviceRequestMapper::toResponseDto).toList())
				.build();
	}

	@Override
	@Transactional
	public ApiResponse<Object> cancelRequest(CancelServiceRequestDto data) {
		log.info("ServiceRequestServiceImpl : Inside cancelRequest()");
		Long customerId = SecurityUtils.currentUserId();

		ServiceRequest request = serviceRequestRepository.findByIdAndCustomerId(data.getId(), customerId)
				.orElseThrow(() -> new ResourceNotFoundException(NOT_FOUND));

		if (!CANCELLABLE_STATUSES.contains(request.getStatus())) {
			throw new BadRequestException("Request cannot be cancelled because it is " + request.getStatus());
		}

		request.setStatus(RequestStatus.CANCELLED);
		request.setCancelledAt(LocalDateTime.now());
		request.getDetails().setCancelReason(ServiceRequestMapper.trimOrNull(data.getReason()));
		request = serviceRequestRepository.save(request);

		return ApiResponse.builder()
				.message("Request cancelled successfully")
				.status(Constants.SUCCESS)
				.statusCode(HttpStatus.OK.value())
				.success(true)
				.data(serviceRequestMapper.toResponseDto(request))
				.build();
	}

	@Override
	@Transactional(readOnly = true)
	public ApiResponse<Object> getBill(ServiceRequestIdDto data) {
		log.info("ServiceRequestServiceImpl : Inside getBill()");
		Long customerId = SecurityUtils.currentUserId();

		ServiceRequest request = serviceRequestRepository.findByIdAndCustomerId(data.getId(), customerId)
				.orElseThrow(() -> new ResourceNotFoundException(NOT_FOUND));
		RequestBill bill = requestBillRepository.findByRequestId(request.getId())
				.orElseThrow(() -> new ResourceNotFoundException(
						"The bill is not ready yet. It is created when the provider completes the job"));

		return ApiResponse.builder()
				.message("Bill fetched successfully")
				.status(Constants.SUCCESS)
				.statusCode(HttpStatus.OK.value())
				.success(true)
				.data(billMapper.toBillDto(bill, request.getDetails()))
				.build();
	}

	@Override
	@Transactional(readOnly = true)
	public ApiResponse<Object> getBusyProviders(ProviderIdsRequestDto data) {
		log.info("ServiceRequestServiceImpl : Inside getBusyProviders()");
		List<RequestStatus> busyStatuses = List.of(
				RequestStatus.ASSIGNED, RequestStatus.ON_THE_WAY, RequestStatus.IN_PROGRESS);

		return ApiResponse.builder()
				.message("Busy providers fetched successfully")
				.status(Constants.SUCCESS)
				.statusCode(HttpStatus.OK.value())
				.success(true)
				.data(serviceRequestRepository.findBusyProviderIds(data.getProviderIds(), busyStatuses))
				.build();
	}
}
