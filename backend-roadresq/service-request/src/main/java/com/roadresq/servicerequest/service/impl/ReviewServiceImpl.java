package com.roadresq.servicerequest.service.impl;

import com.roadresq.servicerequest.common.ApiResponse;
import com.roadresq.servicerequest.common.Constants;
import com.roadresq.servicerequest.dto.ProviderIdsRequestDto;
import com.roadresq.servicerequest.dto.ProviderRatingDto;
import com.roadresq.servicerequest.dto.ProviderReviewsDto;
import com.roadresq.servicerequest.dto.ProviderReviewsRequestDto;
import com.roadresq.servicerequest.dto.RateRequestDto;
import com.roadresq.servicerequest.dto.ReviewResponseDto;
import com.roadresq.servicerequest.dto.ServiceRequestIdDto;
import com.roadresq.servicerequest.entity.RequestReview;
import com.roadresq.servicerequest.entity.RequestStatus;
import com.roadresq.servicerequest.entity.ServiceRequest;
import com.roadresq.servicerequest.exception.BadRequestException;
import com.roadresq.servicerequest.exception.DuplicateResourceException;
import com.roadresq.servicerequest.exception.ResourceNotFoundException;
import com.roadresq.servicerequest.mapper.ServiceRequestMapper;
import com.roadresq.servicerequest.repository.RatingCountView;
import com.roadresq.servicerequest.repository.RequestReviewRepository;
import com.roadresq.servicerequest.repository.ServiceRequestRepository;
import com.roadresq.servicerequest.security.SecurityUtils;
import com.roadresq.servicerequest.service.IReviewService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class ReviewServiceImpl implements IReviewService {

	private static final int DEFAULT_LIMIT = 10;
	private static final int MAX_LIMIT = 50;
	private static final int MY_RATINGS_LIMIT = 20;

	@Autowired
	private ServiceRequestRepository serviceRequestRepository;

	@Autowired
	private RequestReviewRepository requestReviewRepository;

	@Override
	@Transactional
	public ApiResponse<Object> rateRequest(RateRequestDto data) {
		log.info("ReviewServiceImpl : Inside rateRequest()");
		Long customerId = SecurityUtils.currentUserId();

		// findByIdAndCustomerId: a customer can only rate their own request
		ServiceRequest request = serviceRequestRepository.findByIdAndCustomerId(data.getRequestId(), customerId)
				.orElseThrow(() -> new ResourceNotFoundException("Request not found"));
		if (request.getStatus() != RequestStatus.COMPLETED || request.getProviderId() == null) {
			throw new BadRequestException("You can rate a request after the job is completed");
		}
		if (requestReviewRepository.existsByRequestId(request.getId())) {
			throw new DuplicateResourceException("You have already rated this request");
		}

		RequestReview review = new RequestReview();
		review.setRequestId(request.getId());
		review.setCustomerId(customerId);
		review.setProviderUserId(request.getProviderId());
		review.setServiceName(request.getDetails().getServiceName());
		review.setRating(data.getRating());
		review.setComment(ServiceRequestMapper.trimOrNull(data.getComment()));

		try {
			review = requestReviewRepository.save(review);
		} catch (DataIntegrityViolationException e) {
			// two clicks at the same moment: the unique key on request_id lets only one through
			throw new DuplicateResourceException("You have already rated this request");
		}
		return success(HttpStatus.CREATED, "Thank you for your feedback", toDto(review));
	}

	@Override
	@Transactional(readOnly = true)
	public ApiResponse<Object> getReview(ServiceRequestIdDto data) {
		log.info("ReviewServiceImpl : Inside getReview()");
		Long customerId = SecurityUtils.currentUserId();

		ServiceRequest request = serviceRequestRepository.findByIdAndCustomerId(data.getId(), customerId)
				.orElseThrow(() -> new ResourceNotFoundException("Request not found"));
		RequestReview review = requestReviewRepository.findByRequestId(request.getId()).orElse(null);

		return success(HttpStatus.OK, review == null ? "No review yet" : "Review fetched successfully",
				review == null ? null : toDto(review));
	}

	@Override
	@Transactional(readOnly = true)
	public ApiResponse<Object> getProviderRatings(ProviderIdsRequestDto data) {
		log.info("ReviewServiceImpl : Inside getProviderRatings()");
		List<ProviderRatingDto> ratings = requestReviewRepository.summarize(data.getProviderIds()).stream()
				.map(row -> new ProviderRatingDto(row.getProviderUserId(), round1(row.getAverage()), row.getReviewCount()))
				.toList();
		return success(HttpStatus.OK, "Ratings fetched successfully", ratings);
	}

	@Override
	@Transactional(readOnly = true)
	public ApiResponse<Object> getProviderReviews(ProviderReviewsRequestDto data) {
		log.info("ReviewServiceImpl : Inside getProviderReviews()");
		int limit = data.getLimit() == null ? DEFAULT_LIMIT : Math.max(1, Math.min(MAX_LIMIT, data.getLimit()));
		return success(HttpStatus.OK, "Reviews fetched successfully", buildReviews(data.getProviderId(), limit));
	}

	@Override
	@Transactional(readOnly = true)
	public ApiResponse<Object> getMyRatings() {
		log.info("ReviewServiceImpl : Inside getMyRatings()");
		Long providerUserId = SecurityUtils.currentUserId();
		return success(HttpStatus.OK, "Ratings fetched successfully", buildReviews(providerUserId, MY_RATINGS_LIMIT));
	}

	// ---------- helpers ----------

	private ProviderReviewsDto buildReviews(Long providerUserId, int limit) {
		Map<Integer, Long> distribution = new LinkedHashMap<>();
		for (int star = 1; star <= 5; star++) {
			distribution.put(star, 0L);
		}

		long count = 0;
		long starSum = 0;
		for (RatingCountView row : requestReviewRepository.countByRating(providerUserId)) {
			distribution.put(row.getRating(), row.getTotal());
			count += row.getTotal();
			starSum += (long) row.getRating() * row.getTotal();
		}
		Double average = (count == 0) ? null : round1((double) starSum / count);

		List<ReviewResponseDto> reviews = requestReviewRepository
				.findByProviderUserIdOrderByCreatedAtDesc(providerUserId, PageRequest.of(0, limit))
				.stream().map(this::toDto).toList();

		return new ProviderReviewsDto(average, count, distribution, reviews);
	}

	private Double round1(Double value) {
		return value == null ? null : Math.round(value * 10.0) / 10.0;
	}

	private ReviewResponseDto toDto(RequestReview review) {
		return new ReviewResponseDto(review.getRequestId(), review.getServiceName(), review.getRating(),
				review.getComment(), review.getCreatedAt());
	}

	private ApiResponse<Object> success(HttpStatus status, String message, Object data) {
		return ApiResponse.builder()
				.message(message)
				.status(Constants.SUCCESS)
				.statusCode(status.value())
				.success(true)
				.data(data)
				.build();
	}
}
