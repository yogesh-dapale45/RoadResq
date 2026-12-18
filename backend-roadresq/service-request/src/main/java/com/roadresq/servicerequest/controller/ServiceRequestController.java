package com.roadresq.servicerequest.controller;

import com.roadresq.servicerequest.common.ApiResponse;
import com.roadresq.servicerequest.dto.CancelServiceRequestDto;
import com.roadresq.servicerequest.dto.CreateServiceRequestDto;
import com.roadresq.servicerequest.dto.ProviderIdsRequestDto;
import com.roadresq.servicerequest.dto.ServiceRequestFilterDto;
import com.roadresq.servicerequest.dto.ServiceRequestIdDto;
import com.roadresq.servicerequest.service.IServiceRequestService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@Validated
@Slf4j
@RequestMapping("/api/requests")
@PreAuthorize("hasRole('CUSTOMER')")
public class ServiceRequestController {

	@Autowired
	private IServiceRequestService iServiceRequestService;

	@PostMapping("/createRequest")
	public ResponseEntity<ApiResponse<Object>> createRequest(@Valid @RequestBody CreateServiceRequestDto data) {
		log.info("ServiceRequestController : Inside createRequest()");
		return new ResponseEntity<ApiResponse<Object>>(iServiceRequestService.createRequest(data), HttpStatus.CREATED);
	}

	@PostMapping("/getRequest")
	public ResponseEntity<ApiResponse<Object>> getRequest(@Valid @RequestBody ServiceRequestIdDto data) {
		log.info("ServiceRequestController : Inside getRequest()");
		return ResponseEntity.ok(iServiceRequestService.getRequestById(data));
	}

	@PostMapping("/getMyRequests")
	public ResponseEntity<ApiResponse<Object>> getMyRequests(@RequestBody(required = false) ServiceRequestFilterDto data) {
		log.info("ServiceRequestController : Inside getMyRequests()");
		return ResponseEntity.ok(iServiceRequestService.getMyRequests(data));
	}

	@PatchMapping("/cancelRequest")
	public ResponseEntity<ApiResponse<Object>> cancelRequest(@Valid @RequestBody CancelServiceRequestDto data) {
		log.info("ServiceRequestController : Inside cancelRequest()");
		return ResponseEntity.ok(iServiceRequestService.cancelRequest(data));
	}

	@PostMapping("/getBill")
	public ResponseEntity<ApiResponse<Object>> getBill(@Valid @RequestBody ServiceRequestIdDto data) {
		log.info("ServiceRequestController : Inside getBill()");
		return ResponseEntity.ok(iServiceRequestService.getBill(data));
	}

	@PostMapping("/getBusyProviders")
	public ResponseEntity<ApiResponse<Object>> getBusyProviders(@Valid @RequestBody ProviderIdsRequestDto data) {
		log.info("ServiceRequestController : Inside getBusyProviders()");
		return ResponseEntity.ok(iServiceRequestService.getBusyProviders(data));
	}
}
