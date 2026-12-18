package com.roadresq.provider.controller;

import com.roadresq.provider.common.ApiResponse;
import com.roadresq.provider.dto.ProviderApprovalRequestDto;
import com.roadresq.provider.dto.ProviderFilterRequestDto;
import com.roadresq.provider.dto.ProviderIdRequestDto;
import com.roadresq.provider.service.IAdminProviderService;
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
@RequestMapping("/api/admin/providers")
@PreAuthorize("hasRole('ADMIN')")
public class AdminProviderController {

	@Autowired
	private IAdminProviderService iAdminProviderService;

	@PostMapping("/getProviders")
	public ResponseEntity<ApiResponse<Object>> getProviders(@RequestBody(required = false) ProviderFilterRequestDto data) {
		log.info("AdminProviderController : Inside getProviders()");
		return ResponseEntity.ok(iAdminProviderService.getProviders(data));
	}

	@PostMapping("/getProvider")
	public ResponseEntity<ApiResponse<Object>> getProvider(@Valid @RequestBody ProviderIdRequestDto data) {
		log.info("AdminProviderController : Inside getProvider()");
		return ResponseEntity.ok(iAdminProviderService.getProvider(data));
	}

	@PatchMapping("/changeApprovalStatus")
	public ResponseEntity<ApiResponse<Object>> changeApprovalStatus(@Valid @RequestBody ProviderApprovalRequestDto data) {
		log.info("AdminProviderController : Inside changeApprovalStatus()");
		return ResponseEntity.ok(iAdminProviderService.changeApprovalStatus(data));
	}
}
