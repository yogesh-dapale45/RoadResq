package com.roadresq.provider.service.impl;

import com.roadresq.provider.client.IRequestClient;
import com.roadresq.provider.client.JobDto;
import com.roadresq.provider.client.ProviderRatingDto;
import com.roadresq.provider.common.ApiResponse;
import com.roadresq.provider.common.Constants;
import com.roadresq.provider.dto.LocationEvent;
import com.roadresq.provider.dto.ProviderLocationDto;
import com.roadresq.provider.dto.ProviderLocationRequestDto;
import com.roadresq.provider.dto.RequestIdRequestDto;
import com.roadresq.provider.dto.TrackingInfoDto;
import com.roadresq.provider.dto.TrackingResultDto;
import com.roadresq.provider.entity.ProviderProfile;
import com.roadresq.provider.exception.BadRequestException;
import com.roadresq.provider.exception.ResourceNotFoundException;
import com.roadresq.provider.exception.ServiceUnavailableException;
import com.roadresq.provider.repository.ProviderProfileRepository;
import com.roadresq.provider.security.SecurityUtils;
import com.roadresq.provider.service.ITrackingService;
import com.roadresq.provider.tracking.LatestLocationStore;
import com.roadresq.provider.tracking.LocationEventPublisher;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Not @Transactional: it may call service-request over HTTP, and each repository call is its own short transaction.
 */
@Slf4j
@Service
public class TrackingServiceImpl implements ITrackingService {

	private static final List<String> TRACKABLE_STATUSES = List.of("ASSIGNED", "ON_THE_WAY", "IN_PROGRESS");

	@Autowired
	private ProviderProfileRepository providerProfileRepository;

	@Autowired
	private IRequestClient iRequestClient;

	@Autowired
	private LocationEventPublisher locationEventPublisher;

	@Autowired
	private LatestLocationStore latestLocationStore;

	/** The saved location (used for matching) is written at most this often, however frequent the pings are. */
	@Value("${tracking.persist-interval-seconds:30}")
	private long persistIntervalSeconds;

	/** How long "this provider's current job" is remembered, so a ping every 5 seconds does not call service-request every time. */
	@Value("${tracking.active-job-cache-seconds:15}")
	private long activeJobCacheSeconds;

	private record CachedJob(Long requestId, long expiresAtMillis) {
	}

	private final Map<Long, CachedJob> activeJobCache = new ConcurrentHashMap<>();

	@Override
	public ApiResponse<Object> shareLocation(ProviderLocationRequestDto data) {
		Long userId = SecurityUtils.currentUserId();

		ProviderProfile profile = providerProfileRepository.findByUserId(userId)
				.orElseThrow(() -> new ResourceNotFoundException("Open your profile once before sharing your location"));

		// 1) keep the saved location fresh for matching, but do not write on every ping
		LocalDateTime now = LocalDateTime.now();
		if (profile.getLastLocationUpdate() == null
				|| profile.getLastLocationUpdate().isBefore(now.minusSeconds(persistIntervalSeconds))) {
			profile.setLatitude(data.getLatitude());
			profile.setLongitude(data.getLongitude());
			profile.setLastLocationUpdate(now);
			providerProfileRepository.save(profile);
		}

		// 2) while the provider has a job, broadcast the position to the customer
		Long requestId = findActiveRequestId(userId);   // service-request knows the provider by user id
		if (requestId != null) {
			try {
				locationEventPublisher.publish(new LocationEvent(
						profile.getProviderId(), requestId, data.getLatitude(), data.getLongitude(), System.currentTimeMillis()));
			} catch (RuntimeException e) {
				// Kafka is down: the location is still saved, only the live push is lost
				log.warn("Could not publish location event: {}", e.getMessage());
			}
		}

		return success("Location shared", new TrackingResultDto(requestId != null, requestId));
	}

	@Override
	public ApiResponse<Object> getProviderLocation(RequestIdRequestDto data) {
		log.info("TrackingServiceImpl : Inside getProviderLocation()");

		// forwards the customer's token, so this fails with 404 unless the request is theirs
		JobDto request = iRequestClient.getRequestAsCustomer(data.getRequestId(), null);
		if (request.getProviderUserId() == null || !TRACKABLE_STATUSES.contains(request.getStatus())) {
			throw new BadRequestException("Tracking is available after a provider accepts, until the job is finished");
		}

		ProviderProfile provider = providerProfileRepository.findByUserId(request.getProviderUserId())
				.orElseThrow(() -> new ResourceNotFoundException("Provider not found"));

		TrackingInfoDto.TrackingInfoDtoBuilder info = TrackingInfoDto.builder()
				.requestId(request.getId())
				.status(request.getStatus())
				.providerId(provider.getProviderId())
				.providerName(provider.getName())
				.providerPhone(provider.getPhone());

		ProviderRatingDto rating = fetchRating(provider.getUserId());
		info.averageRating(rating == null ? null : rating.getAverage())
				.ratingCount(rating == null ? 0 : rating.getReviewCount());

		ProviderLocationDto live = latestLocationStore.get(request.getId());
		if (live != null) {
			info.latitude(live.getLatitude()).longitude(live.getLongitude()).updatedAt(live.getUpdatedAt()).live(true);
		} else if (provider.getLatitude() != null && provider.getLongitude() != null) {
			// no live point yet: fall back to the last saved position
			long savedAt = provider.getLastLocationUpdate() == null
					? System.currentTimeMillis()
					: provider.getLastLocationUpdate().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
			info.latitude(provider.getLatitude()).longitude(provider.getLongitude()).updatedAt(savedAt).live(false);
		}

		return success("Provider location fetched successfully", info.build());
	}

	// ---------- helpers ----------

	/** The provider's rating, or null when there is none (or service-request cannot be reached). */
	private ProviderRatingDto fetchRating(Long providerUserId) {
		try {
			return iRequestClient.getProviderRatings(List.of(providerUserId)).get(providerUserId);
		} catch (ServiceUnavailableException e) {
			log.warn("Could not load the provider's rating: {}", e.getMessage());
			return null;
		}
	}

	private Long findActiveRequestId(Long userId) {
		long now = System.currentTimeMillis();
		CachedJob cached = activeJobCache.get(userId);
		if (cached != null && cached.expiresAtMillis() > now) {
			return cached.requestId();
		}
		try {
			JobDto job = iRequestClient.getMyActiveJob();
			Long requestId = (job == null) ? null : job.getId();
			activeJobCache.put(userId, new CachedJob(requestId, now + activeJobCacheSeconds * 1000));
			return requestId;
		} catch (ServiceUnavailableException e) {
			log.warn("Could not check the provider's active job: {}", e.getMessage());
			return null;
		}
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
