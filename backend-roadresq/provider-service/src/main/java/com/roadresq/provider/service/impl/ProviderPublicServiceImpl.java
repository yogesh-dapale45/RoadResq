package com.roadresq.provider.service.impl;

import com.roadresq.provider.client.IRequestClient;
import com.roadresq.provider.client.ProviderReviewsDto;
import com.roadresq.provider.common.ApiResponse;
import com.roadresq.provider.common.Constants;
import com.roadresq.provider.dto.ProviderIdRequestDto;
import com.roadresq.provider.dto.ProviderPublicProfileDto;
import com.roadresq.provider.entity.ApprovalStatus;
import com.roadresq.provider.entity.OfferedService;
import com.roadresq.provider.entity.ProviderProfile;
import com.roadresq.provider.exception.ResourceNotFoundException;
import com.roadresq.provider.exception.ServiceUnavailableException;
import com.roadresq.provider.repository.OfferedServiceRepository;
import com.roadresq.provider.repository.ProviderProfileRepository;
import com.roadresq.provider.service.IProviderPublicService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/** Not @Transactional: it calls service-request over HTTP, and each repository call is its own short transaction. */
@Slf4j
@Service
public class ProviderPublicServiceImpl implements IProviderPublicService {

	private static final int REVIEWS_SHOWN = 10;

	@Autowired
	private ProviderProfileRepository providerProfileRepository;

	@Autowired
	private OfferedServiceRepository offeredServiceRepository;

	@Autowired
	private IRequestClient iRequestClient;

	@Override
	public ApiResponse<Object> getPublicProfile(ProviderIdRequestDto data) {
		log.info("ProviderPublicServiceImpl : Inside getPublicProfile()");

		// only approved providers are visible to customers
		ProviderProfile profile = providerProfileRepository.findById(data.getProviderId())
				.filter(p -> p.getApprovalStatus() == ApprovalStatus.APPROVED)
				.orElseThrow(() -> new ResourceNotFoundException("Provider not found"));

		List<Long> serviceTypeIds = offeredServiceRepository.findByProviderId(profile.getProviderId()).stream()
				.map(OfferedService::getServiceTypeId).sorted().toList();

		// reviews are a nicety: if service-request is down the profile still opens, just without them
		ProviderReviewsDto reviews = null;
		try {
			reviews = iRequestClient.getProviderReviews(profile.getUserId(), REVIEWS_SHOWN);
		} catch (ServiceUnavailableException e) {
			log.warn("Could not load reviews: {}", e.getMessage());
		}

		ProviderPublicProfileDto result = ProviderPublicProfileDto.builder()
				.providerId(profile.getProviderId())
				.name(profile.getName())
				.memberSince(profile.getCreatedAt())
				.serviceRadiusKm(profile.getServiceRadiusKm())
				.serviceTypeIds(serviceTypeIds)
				.averageRating(reviews == null ? null : reviews.getAverage())
				.ratingCount(reviews == null ? 0 : reviews.getReviewCount())
				.distribution(reviews == null ? Map.of() : reviews.getDistribution())
				.reviews(reviews == null ? List.of() : reviews.getReviews())
				.build();

		return ApiResponse.builder()
				.message("Provider fetched successfully")
				.status(Constants.SUCCESS)
				.statusCode(HttpStatus.OK.value())
				.success(true)
				.data(result)
				.build();
	}
}
