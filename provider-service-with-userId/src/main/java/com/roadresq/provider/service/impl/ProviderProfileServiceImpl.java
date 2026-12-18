package com.roadresq.provider.service.impl;

import com.roadresq.provider.client.ICatalogueClient;
import com.roadresq.provider.client.IUserClient;
import com.roadresq.provider.client.ServiceTypeDto;
import com.roadresq.provider.client.UserProfileDto;
import com.roadresq.provider.common.ApiResponse;
import com.roadresq.provider.common.Constants;
import com.roadresq.provider.dto.ProviderAvailabilityRequestDto;
import com.roadresq.provider.dto.ProviderLocationRequestDto;
import com.roadresq.provider.dto.ProviderProfileResponseDto;
import com.roadresq.provider.dto.ProviderServicesRequestDto;
import com.roadresq.provider.dto.UpdateRadiusRequestDto;
import com.roadresq.provider.entity.ApprovalStatus;
import com.roadresq.provider.entity.OfferedService;
import com.roadresq.provider.entity.ProviderProfile;
import com.roadresq.provider.exception.BadRequestException;
import com.roadresq.provider.exception.ForbiddenException;
import com.roadresq.provider.mapper.ProviderMapper;
import com.roadresq.provider.repository.OfferedServiceRepository;
import com.roadresq.provider.repository.ProviderProfileRepository;
import com.roadresq.provider.security.SecurityUtils;
import com.roadresq.provider.service.IProviderProfileService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Methods here are deliberately not @Transactional: several of them call other services over HTTP,
 * and we do not want a database transaction open while waiting. Each repository call is its own
 * short transaction; the one multi-step change (updateServices) uses a TransactionTemplate.
 */
@Slf4j
@Service
public class ProviderProfileServiceImpl implements IProviderProfileService {

	@Autowired
	private ProviderProfileRepository providerProfileRepository;

	@Autowired
	private OfferedServiceRepository offeredServiceRepository;

	@Autowired
	private ICatalogueClient iCatalogueClient;

	@Autowired
	private IUserClient iUserClient;

	@Autowired
	private TransactionTemplate transactionTemplate;

	@Autowired
	private ProviderMapper providerMapper;

	@Override
	public ApiResponse<Object> getMyProfile() {
		log.info("ProviderProfileServiceImpl : Inside getMyProfile()");
		Long userId = SecurityUtils.currentUserId();
		ProviderProfile profile = getOrCreateProfile(userId);
		return success("Profile fetched successfully", toDto(profile));
	}

	@Override
	public ApiResponse<Object> updateRadius(UpdateRadiusRequestDto data) {
		log.info("ProviderProfileServiceImpl : Inside updateRadius()");
		Long userId = SecurityUtils.currentUserId();
		ProviderProfile profile = getOrCreateProfile(userId);
		profile.setServiceRadiusKm(data.getServiceRadiusKm());
		profile = providerProfileRepository.save(profile);
		return success("Service radius updated successfully", toDto(profile));
	}

	/** Replaces the provider's offered services with the given list. */
	@Override
	public ApiResponse<Object> updateServices(ProviderServicesRequestDto data) {
		log.info("ProviderProfileServiceImpl : Inside updateServices()");
		Long userId = SecurityUtils.currentUserId();
		ProviderProfile profile = getOrCreateProfile(userId);
		Long providerId = profile.getProviderId();   // the profile's own id: what provider_services points to

		Set<Long> requested = new LinkedHashSet<>(data.getServiceTypeIds());
		if (!fetchActiveServiceIds().containsAll(requested)) {
			throw new BadRequestException("One or more selected services do not exist or are not active");
		}

		transactionTemplate.executeWithoutResult(status -> {
			List<OfferedService> existing = offeredServiceRepository.findByProviderId(providerId);
			Set<Long> existingIds = existing.stream().map(OfferedService::getServiceTypeId).collect(Collectors.toSet());

			// Only add/remove the difference. Delete-all-then-insert would hit the unique key,
			// because Hibernate runs inserts before deletes.
			List<OfferedService> toRemove = existing.stream()
					.filter(o -> !requested.contains(o.getServiceTypeId())).toList();
			List<OfferedService> toAdd = requested.stream()
					.filter(id -> !existingIds.contains(id))
					.map(id -> new OfferedService(providerId, id)).toList();

			offeredServiceRepository.deleteAll(toRemove);
			offeredServiceRepository.saveAll(toAdd);
		});

		return success("Services updated successfully",
				providerMapper.toProfileDto(profile, requested.stream().sorted().toList()));
	}

	@Override
	public ApiResponse<Object> updateLocation(ProviderLocationRequestDto data) {
		log.info("ProviderProfileServiceImpl : Inside updateLocation()");
		Long userId = SecurityUtils.currentUserId();
		ProviderProfile profile = getOrCreateProfile(userId);
		profile.setLatitude(data.getLatitude());
		profile.setLongitude(data.getLongitude());
		profile.setLastLocationUpdate(LocalDateTime.now());
		profile = providerProfileRepository.save(profile);
		return success("Location updated successfully", toDto(profile));
	}

	@Override
	public ApiResponse<Object> setAvailability(ProviderAvailabilityRequestDto data) {
		log.info("ProviderProfileServiceImpl : Inside setAvailability()");
		Long userId = SecurityUtils.currentUserId();
		ProviderProfile profile = getOrCreateProfile(userId);
		boolean goingAvailable = Boolean.TRUE.equals(data.getAvailable());

		if (goingAvailable) {
			if (profile.getApprovalStatus() != ApprovalStatus.APPROVED) {
				throw new ForbiddenException("Your account is not approved yet");
			}
			if (profile.getLatitude() == null || profile.getLongitude() == null) {
				throw new BadRequestException("Set your location before going available");
			}
			if (!offeredServiceRepository.existsByProviderId(profile.getProviderId())) {
				throw new BadRequestException("Select at least one service before going available");
			}
		}

		profile.setAvailable(goingAvailable);
		profile = providerProfileRepository.save(profile);
		return success(goingAvailable ? "You are now available for requests" : "You are now unavailable",
				toDto(profile));
	}

	// ---------- helpers ----------

	/** Finds the provider's profile, creating it (PENDING) from user-service data on first use. */
	private ProviderProfile getOrCreateProfile(Long userId) {
		return providerProfileRepository.findByUserId(userId).orElseGet(() -> createProfile(userId));
	}

	private ProviderProfile createProfile(Long userId) {
		UserProfileDto user = iUserClient.getMyProviderProfile();

		ProviderProfile profile = new ProviderProfile();
		profile.setUserId(userId);
		profile.setName(user.getName());
		profile.setEmail(user.getEmail());
		profile.setPhone(user.getPhone());

		try {
			return providerProfileRepository.saveAndFlush(profile);
		} catch (DataIntegrityViolationException e) {
			// another request created the same profile at the same moment; use that one
			return providerProfileRepository.findByUserId(userId).orElseThrow(() -> e);
		}
	}

	private ProviderProfileResponseDto toDto(ProviderProfile profile) {
		return providerMapper.toProfileDto(profile, serviceIdsOf(profile.getProviderId()));
	}

	private List<Long> serviceIdsOf(Long providerId) {
		return offeredServiceRepository.findByProviderId(providerId).stream()
				.map(OfferedService::getServiceTypeId).sorted().toList();
	}

	/** Ids of all currently active services in the catalogue. */
	private Set<Long> fetchActiveServiceIds() {
		return iCatalogueClient.getActiveServices().stream()
				.map(ServiceTypeDto::getId).collect(Collectors.toSet());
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
