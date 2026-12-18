package com.roadresq.servicerequest.controller;

import com.roadresq.servicerequest.common.ApiResponse;
import com.roadresq.servicerequest.dto.CompleteRequestDto;
import com.roadresq.servicerequest.dto.ServiceRequestFilterDto;
import com.roadresq.servicerequest.dto.ServiceRequestIdDto;
import com.roadresq.servicerequest.dto.UpdateProgressRequestDto;
import com.roadresq.servicerequest.service.IProviderRequestService;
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
@RequestMapping("/api/requests")
@PreAuthorize("hasRole('PROVIDER')")
public class ProviderRequestController {

	@Autowired
	private IProviderRequestService iProviderRequestService;

	@GetMapping("/getNearbyRequests")
	public ResponseEntity<ApiResponse<Object>> getNearbyRequests() {
		log.info("ProviderRequestController : Inside getNearbyRequests()");
		return ResponseEntity.ok(iProviderRequestService.getNearbyRequests());
	}

	@PostMapping("/acceptRequest")
	public ResponseEntity<ApiResponse<Object>> acceptRequest(@Valid @RequestBody ServiceRequestIdDto data) {
		log.info("ProviderRequestController : Inside acceptRequest()");
		return ResponseEntity.ok(iProviderRequestService.acceptRequest(data));
	}

	@PostMapping("/getMyJobs")
	public ResponseEntity<ApiResponse<Object>> getMyJobs(@RequestBody(required = false) ServiceRequestFilterDto data) {
		log.info("ProviderRequestController : Inside getMyJobs()");
		return ResponseEntity.ok(iProviderRequestService.getMyJobs(data));
	}

	@PatchMapping("/updateProgress")
	public ResponseEntity<ApiResponse<Object>> updateProgress(@Valid @RequestBody UpdateProgressRequestDto data) {
		log.info("ProviderRequestController : Inside updateProgress()");
		return ResponseEntity.ok(iProviderRequestService.updateProgress(data));
	}

	@PatchMapping("/completeRequest")
	public ResponseEntity<ApiResponse<Object>> completeRequest(@Valid @RequestBody CompleteRequestDto data) {
		log.info("ProviderRequestController : Inside completeRequest()");
		return ResponseEntity.ok(iProviderRequestService.completeRequest(data));
	}
}
