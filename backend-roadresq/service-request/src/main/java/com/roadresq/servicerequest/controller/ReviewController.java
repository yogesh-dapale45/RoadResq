package com.roadresq.servicerequest.controller;

import com.roadresq.servicerequest.common.ApiResponse;
import com.roadresq.servicerequest.dto.ProviderIdsRequestDto;
import com.roadresq.servicerequest.dto.ProviderReviewsRequestDto;
import com.roadresq.servicerequest.dto.RateRequestDto;
import com.roadresq.servicerequest.dto.ServiceRequestIdDto;
import com.roadresq.servicerequest.service.IReviewService;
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
public class ReviewController {

	@Autowired
	private IReviewService iReviewService;

	// ---------- customer ----------

	@PostMapping("/rateRequest")
	@PreAuthorize("hasRole('CUSTOMER')")
	public ResponseEntity<ApiResponse<Object>> rateRequest(@Valid @RequestBody RateRequestDto data) {
		log.info("ReviewController : Inside rateRequest()");
		return new ResponseEntity<ApiResponse<Object>>(iReviewService.rateRequest(data), HttpStatus.CREATED);
	}

	@PostMapping("/getReview")
	@PreAuthorize("hasRole('CUSTOMER')")
	public ResponseEntity<ApiResponse<Object>> getReview(@Valid @RequestBody ServiceRequestIdDto data) {
		log.info("ReviewController : Inside getReview()");
		return ResponseEntity.ok(iReviewService.getReview(data));
	}

	// used by provider-service (it forwards the customer's token) to show ratings to customers

	@PostMapping("/getProviderRatings")
	@PreAuthorize("hasRole('CUSTOMER')")
	public ResponseEntity<ApiResponse<Object>> getProviderRatings(@Valid @RequestBody ProviderIdsRequestDto data) {
		log.info("ReviewController : Inside getProviderRatings()");
		return ResponseEntity.ok(iReviewService.getProviderRatings(data));
	}

	@PostMapping("/getProviderReviews")
	@PreAuthorize("hasRole('CUSTOMER')")
	public ResponseEntity<ApiResponse<Object>> getProviderReviews(@Valid @RequestBody ProviderReviewsRequestDto data) {
		log.info("ReviewController : Inside getProviderReviews()");
		return ResponseEntity.ok(iReviewService.getProviderReviews(data));
	}

	// ---------- provider ----------

	@GetMapping("/getMyRatings")
	@PreAuthorize("hasRole('PROVIDER')")
	public ResponseEntity<ApiResponse<Object>> getMyRatings() {
		log.info("ReviewController : Inside getMyRatings()");
		return ResponseEntity.ok(iReviewService.getMyRatings());
	}
}
