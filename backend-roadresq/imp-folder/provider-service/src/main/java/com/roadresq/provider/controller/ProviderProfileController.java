package com.roadresq.provider.controller;

import com.roadresq.provider.common.ApiResponse;
import com.roadresq.provider.dto.ProviderAvailabilityRequestDto;
import com.roadresq.provider.dto.ProviderLocationRequestDto;
import com.roadresq.provider.dto.ProviderServicesRequestDto;
import com.roadresq.provider.dto.UpdateRadiusRequestDto;
import com.roadresq.provider.service.IProviderProfileService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@Validated
@Slf4j
@RequestMapping("/api/provider")
@PreAuthorize("hasRole('PROVIDER')")
public class ProviderProfileController {

	@Autowired
	private IProviderProfileService iProviderProfileService;

	@GetMapping("/getMyProfile")
	public ResponseEntity<ApiResponse<Object>> getMyProfile() {
		log.info("ProviderProfileController : Inside getMyProfile()");
		return ResponseEntity.ok(iProviderProfileService.getMyProfile());
	}

	@PutMapping("/updateRadius")
	public ResponseEntity<ApiResponse<Object>> updateRadius(@Valid @RequestBody UpdateRadiusRequestDto data) {
		log.info("ProviderProfileController : Inside updateRadius()");
		return ResponseEntity.ok(iProviderProfileService.updateRadius(data));
	}

	@PutMapping("/updateServices")
	public ResponseEntity<ApiResponse<Object>> updateServices(@Valid @RequestBody ProviderServicesRequestDto data) {
		log.info("ProviderProfileController : Inside updateServices()");
		return ResponseEntity.ok(iProviderProfileService.updateServices(data));
	}

	@PutMapping("/updateLocation")
	public ResponseEntity<ApiResponse<Object>> updateLocation(@Valid @RequestBody ProviderLocationRequestDto data) {
		log.info("ProviderProfileController : Inside updateLocation()");
		return ResponseEntity.ok(iProviderProfileService.updateLocation(data));
	}

	@PatchMapping("/setAvailability")
	public ResponseEntity<ApiResponse<Object>> setAvailability(@Valid @RequestBody ProviderAvailabilityRequestDto data) {
		log.info("ProviderProfileController : Inside setAvailability()");
		return ResponseEntity.ok(iProviderProfileService.setAvailability(data));
	}
}
