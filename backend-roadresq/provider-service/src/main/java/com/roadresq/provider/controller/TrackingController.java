package com.roadresq.provider.controller;

import com.roadresq.provider.common.ApiResponse;
import com.roadresq.provider.dto.NearbyProviderRequestDto;
import com.roadresq.provider.dto.ProviderIdRequestDto;
import com.roadresq.provider.dto.ProviderLocationRequestDto;
import com.roadresq.provider.dto.RequestIdRequestDto;
import com.roadresq.provider.service.INearbyProviderService;
import com.roadresq.provider.service.IProviderPublicService;
import com.roadresq.provider.service.ITrackingService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Validated
@Slf4j
public class TrackingController {

	@Autowired
	private ITrackingService iTrackingService;

	@Autowired
	private INearbyProviderService iNearbyProviderService;

	@Autowired
	private IProviderPublicService iProviderPublicService;

	// ---------- provider ----------

	@PostMapping("/api/provider/shareLocation")
	@PreAuthorize("hasRole('PROVIDER')")
	public ResponseEntity<ApiResponse<Object>> shareLocation(@Valid @RequestBody ProviderLocationRequestDto data) {
		log.info("TrackingController : Inside shareLocation()");
		return ResponseEntity.ok(iTrackingService.shareLocation(data));
	}

	// ---------- customer ----------

	@PostMapping("/api/tracking/getProviderLocation")
	@PreAuthorize("hasRole('CUSTOMER')")
	public ResponseEntity<ApiResponse<Object>> getProviderLocation(@Valid @RequestBody RequestIdRequestDto data) {
		log.info("TrackingController : Inside getProviderLocation()");
		return ResponseEntity.ok(iTrackingService.getProviderLocation(data));
	}

	@PostMapping("/api/tracking/nearbyProviders")
	@PreAuthorize("hasRole('CUSTOMER')")
	public ResponseEntity<ApiResponse<Object>> nearbyProviders(@Valid @RequestBody NearbyProviderRequestDto data) {
		log.info("TrackingController : Inside nearbyProviders()");
		return ResponseEntity.ok(iNearbyProviderService.getNearbyProviders(data));
	}

	@PostMapping("/api/provider/getPublicProfile")
	@PreAuthorize("hasRole('CUSTOMER')")
	public ResponseEntity<ApiResponse<Object>> getPublicProfile(@Valid @RequestBody ProviderIdRequestDto data) {
		log.info("TrackingController : Inside getPublicProfile()");
		return ResponseEntity.ok(iProviderPublicService.getPublicProfile(data));
	}
}
