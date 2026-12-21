package com.roadresq.provider.service.impl;

import com.roadresq.provider.client.IRequestClient;
import com.roadresq.provider.client.ProviderRatingDto;
import com.roadresq.provider.exception.ServiceUnavailableException;
import com.roadresq.provider.common.ApiResponse;
import com.roadresq.provider.common.Constants;
import com.roadresq.provider.dto.NearbyProviderDto;
import com.roadresq.provider.dto.NearbyProviderRequestDto;
import com.roadresq.provider.entity.ApprovalStatus;
import com.roadresq.provider.entity.OfferedService;
import com.roadresq.provider.entity.ProviderProfile;
import com.roadresq.provider.repository.OfferedServiceRepository;
import com.roadresq.provider.repository.ProviderProfileRepository;
import com.roadresq.provider.service.INearbyProviderService;
import com.roadresq.provider.util.GeoUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
public class NearbyProviderServiceImpl implements INearbyProviderService {

	/** Providers set their own radius (max 100 km), so the database search uses the largest possible one. */
	private static final double MAX_SEARCH_RADIUS_KM = 100.0;
	private static final int MAX_RESULTS = 20;

	@Autowired
	private ProviderProfileRepository providerProfileRepository;

	@Autowired
	private OfferedServiceRepository offeredServiceRepository;

	@Autowired
	private IRequestClient iRequestClient;

	@Value("${matching.max-location-age-minutes:30}")
	private long maxLocationAgeMinutes;

	/**
	 * A provider is listed when ALL of these are true:
	 * approved, available, location updated recently, not busy with a job,
	 * offers the chosen service (if one was chosen), and the point is inside THEIR OWN service radius.
	 */
	@Override
	public ApiResponse<Object> getNearbyProviders(NearbyProviderRequestDto data) {
		log.info("NearbyProviderServiceImpl : Inside getNearbyProviders()");
		double lat = data.getLatitude();
		double lng = data.getLongitude();

		// 1) cheap filter in the database: approved + available + fresh location, inside a big square
		GeoUtils.BoundingBox box = GeoUtils.boundingBox(lat, lng, MAX_SEARCH_RADIUS_KM);
		List<ProviderProfile> candidates = providerProfileRepository.findAvailableInArea(
				ApprovalStatus.APPROVED, LocalDateTime.now().minusMinutes(maxLocationAgeMinutes),
				box.minLat(), box.maxLat(), box.minLng(), box.maxLng());
		if (candidates.isEmpty()) {
			return success("No providers are available near this location right now", List.of());
		}

		List<Long> ids = candidates.stream().map(ProviderProfile::getProviderId).toList();        // for provider_services
		List<Long> userIds = candidates.stream().map(ProviderProfile::getUserId).toList();         // service-request knows providers by user id
		Map<Long, Set<Long>> servicesByProvider = offeredServiceRepository.findByProviderIdIn(ids).stream()
				.collect(Collectors.groupingBy(OfferedService::getProviderId,
						Collectors.mapping(OfferedService::getServiceTypeId, Collectors.toSet())));
		Set<Long> busyProviders = iRequestClient.getBusyProviderIds(userIds);

		// 2) exact checks
		List<NearbyProviderDto> result = new ArrayList<>();
		for (ProviderProfile provider : candidates) {
			if (busyProviders.contains(provider.getUserId())) {
				continue;
			}
			Set<Long> offered = servicesByProvider.getOrDefault(provider.getProviderId(), Set.of());
			if (data.getServiceTypeId() != null && !offered.contains(data.getServiceTypeId())) {
				continue;
			}
			double distance = GeoUtils.distanceKm(lat, lng, provider.getLatitude(), provider.getLongitude());
			if (distance > provider.getServiceRadiusKm()) {
				continue;   // this provider does not travel that far
			}
			result.add(new NearbyProviderDto(
					provider.getProviderId(),
					provider.getName(),
					round(distance, 100.0),
					provider.getServiceRadiusKm(),
					round(provider.getLatitude(), 1000.0),     // about 100 m: enough for a map, not a street address
					round(provider.getLongitude(), 1000.0),
					offered.stream().sorted().toList(),
					null, 0L));   // rating is filled in below
		}
		result.sort(Comparator.comparingDouble(NearbyProviderDto::getDistanceKm));
		List<NearbyProviderDto> top = result.size() > MAX_RESULTS ? result.subList(0, MAX_RESULTS) : result;

		// ratings: one call for all providers in the list (service-request knows them by user id)
		Map<Long, Long> userIdByProviderId = candidates.stream()
				.collect(Collectors.toMap(ProviderProfile::getProviderId, ProviderProfile::getUserId));
		Map<Long, ProviderRatingDto> ratings = fetchRatings(
				top.stream().map(dto -> userIdByProviderId.get(dto.getProviderId())).toList());
		for (NearbyProviderDto dto : top) {
			ProviderRatingDto rating = ratings.get(userIdByProviderId.get(dto.getProviderId()));
			if (rating != null) {
				dto.setAverageRating(rating.getAverage());
				dto.setRatingCount(rating.getReviewCount());
			}
		}

		String message = top.isEmpty()
				? "No providers are available near this location right now"
				: top.size() + " provider(s) available near this location";
		return success(message, top);
	}

	private Map<Long, ProviderRatingDto> fetchRatings(List<Long> providerUserIds) {
		try {
			return iRequestClient.getProviderRatings(providerUserIds);
		} catch (ServiceUnavailableException e) {
			log.warn("Could not load ratings: {}", e.getMessage());   // the list still works, just without stars
			return Map.of();
		}
	}

	private double round(double value, double factor) {
		return Math.round(value * factor) / factor;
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
