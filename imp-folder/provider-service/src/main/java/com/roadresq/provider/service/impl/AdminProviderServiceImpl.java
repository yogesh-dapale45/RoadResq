package com.roadresq.provider.service.impl;

import com.roadresq.provider.common.ApiResponse;
import com.roadresq.provider.common.Constants;
import com.roadresq.provider.dto.ProviderApprovalRequestDto;
import com.roadresq.provider.dto.ProviderFilterRequestDto;
import com.roadresq.provider.dto.ProviderIdRequestDto;
import com.roadresq.provider.entity.ApprovalStatus;
import com.roadresq.provider.entity.OfferedService;
import com.roadresq.provider.entity.ProviderProfile;
import com.roadresq.provider.exception.BadRequestException;
import com.roadresq.provider.exception.ResourceNotFoundException;
import com.roadresq.provider.mapper.ProviderMapper;
import com.roadresq.provider.repository.OfferedServiceRepository;
import com.roadresq.provider.repository.ProviderProfileRepository;
import com.roadresq.provider.service.IAdminProviderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
public class AdminProviderServiceImpl implements IAdminProviderService {

	private static final String NOT_FOUND =
			"Provider profile not found (the provider must open their profile once first)";

	/** Allowed status changes: current status -> statuses an admin may move it to. */
	private static final Map<ApprovalStatus, Set<ApprovalStatus>> ALLOWED_TRANSITIONS = new EnumMap<>(ApprovalStatus.class);

	static {
		ALLOWED_TRANSITIONS.put(ApprovalStatus.PENDING, EnumSet.of(ApprovalStatus.APPROVED, ApprovalStatus.REJECTED));
		ALLOWED_TRANSITIONS.put(ApprovalStatus.APPROVED, EnumSet.of(ApprovalStatus.SUSPENDED));
		ALLOWED_TRANSITIONS.put(ApprovalStatus.REJECTED, EnumSet.of(ApprovalStatus.APPROVED));
		ALLOWED_TRANSITIONS.put(ApprovalStatus.SUSPENDED, EnumSet.of(ApprovalStatus.APPROVED));
	}

	@Autowired
	private ProviderProfileRepository providerProfileRepository;

	@Autowired
	private OfferedServiceRepository offeredServiceRepository;

	@Autowired
	private ProviderMapper providerMapper;

	@Override
	@Transactional(readOnly = true)
	public ApiResponse<Object> getProviders(ProviderFilterRequestDto data) {
		log.info("AdminProviderServiceImpl : Inside getProviders()");

		ApprovalStatus status = (data == null) ? null : data.getStatus();
		List<ProviderProfile> profiles = (status == null)
				? providerProfileRepository.findAllByOrderByCreatedAtDesc()
				: providerProfileRepository.findByApprovalStatusOrderByCreatedAtDesc(status);

		// one query for all offered services instead of one per provider
		Map<Long, List<Long>> servicesByProvider = profiles.isEmpty()
				? Map.of()
				: offeredServiceRepository.findByProviderIdIn(profiles.stream().map(ProviderProfile::getProviderId).toList())
						.stream()
						.collect(Collectors.groupingBy(OfferedService::getProviderId,
								Collectors.mapping(OfferedService::getServiceTypeId, Collectors.toList())));

		return success("Providers fetched successfully",
				profiles.stream()
						.map(p -> providerMapper.toProfileDto(p, servicesByProvider.getOrDefault(p.getProviderId(), List.of())))
						.toList());
	}

	@Override
	@Transactional(readOnly = true)
	public ApiResponse<Object> getProvider(ProviderIdRequestDto data) {
		log.info("AdminProviderServiceImpl : Inside getProvider()");
		ProviderProfile profile = findProfile(data.getProviderId());
		return success("Provider fetched successfully",
				providerMapper.toProfileDto(profile, serviceIdsOf(profile.getProviderId())));
	}

	@Override
	@Transactional
	public ApiResponse<Object> changeApprovalStatus(ProviderApprovalRequestDto data) {
		log.info("AdminProviderServiceImpl : Inside changeApprovalStatus()");

		ProviderProfile profile = findProfile(data.getProviderId());
		ApprovalStatus current = profile.getApprovalStatus();
		ApprovalStatus target = data.getStatus();

		if (!ALLOWED_TRANSITIONS.getOrDefault(current, Set.of()).contains(target)) {
			throw new BadRequestException("Cannot change provider status from " + current + " to " + target);
		}

		boolean needsReason = target == ApprovalStatus.REJECTED || target == ApprovalStatus.SUSPENDED;
		String reason = (data.getReason() == null || data.getReason().isBlank()) ? null : data.getReason().trim();
		if (needsReason && reason == null) {
			throw new BadRequestException("A reason is required when status is " + target);
		}

		profile.setApprovalStatus(target);
		profile.setApprovalReason(needsReason ? reason : null);
		if (needsReason) {
			profile.setAvailable(false);   // a rejected or suspended provider must stop receiving requests
		}
		providerProfileRepository.save(profile);

		return success("Provider status changed to " + target,
				providerMapper.toProfileDto(profile, serviceIdsOf(profile.getProviderId())));
	}

	// ---------- helpers ----------

	private ProviderProfile findProfile(Long providerId) {
		return providerProfileRepository.findByProviderId(providerId)
				.orElseThrow(() -> new ResourceNotFoundException(NOT_FOUND));
	}

	private List<Long> serviceIdsOf(Long providerId) {
		return offeredServiceRepository.findByProviderId(providerId).stream()
				.map(OfferedService::getServiceTypeId).sorted().toList();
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
