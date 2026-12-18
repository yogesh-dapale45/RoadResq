package com.roadresq.provider.tracking;

import com.roadresq.provider.dto.ProviderLocationDto;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The newest position per request, kept in memory.
 * A customer who opens the tracking screen in the middle of a trip gets this immediately,
 * instead of waiting for the provider's next ping.
 */
@Component
public class LatestLocationStore {

	private static final long KEEP_FOR_MS = 60 * 60 * 1000L;   // one hour
	private static final long CLEAN_EVERY_MS = 10 * 60 * 1000L;

	private final Map<Long, ProviderLocationDto> latestByRequest = new ConcurrentHashMap<>();
	private volatile long lastCleanup = System.currentTimeMillis();

	public void put(ProviderLocationDto location) {
		latestByRequest.put(location.getRequestId(), location);
		cleanUpIfDue();
	}

	public ProviderLocationDto get(Long requestId) {
		return latestByRequest.get(requestId);
	}

	/** Forgets positions of requests that have been quiet for an hour. */
	private void cleanUpIfDue() {
		long now = System.currentTimeMillis();
		if (now - lastCleanup < CLEAN_EVERY_MS) {
			return;
		}
		lastCleanup = now;
		latestByRequest.values().removeIf(location -> now - location.getUpdatedAt() > KEEP_FOR_MS);
	}
}
