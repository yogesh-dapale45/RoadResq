package com.roadresq.servicerequest.service;

import com.roadresq.servicerequest.common.ApiResponse;
import com.roadresq.servicerequest.dto.ProviderIdsRequestDto;
import com.roadresq.servicerequest.dto.ProviderReviewsRequestDto;
import com.roadresq.servicerequest.dto.RateRequestDto;
import com.roadresq.servicerequest.dto.ServiceRequestIdDto;

/** Ratings and feedback. The logged-in user's id is read from the JWT inside the implementation. */
public interface IReviewService {

	/** Customer: rate a COMPLETED request once (1 to 5 stars + optional feedback). */
	ApiResponse<Object> rateRequest(RateRequestDto data);

	/** Customer: my review of one of my requests, or no data if I have not rated it yet. */
	ApiResponse<Object> getReview(ServiceRequestIdDto data);

	/** Average rating of several providers at once (provider ids = USER ids). Used by provider-service. */
	ApiResponse<Object> getProviderRatings(ProviderIdsRequestDto data);

	/** One provider's rating summary and latest reviews (provider id = USER id). Used by provider-service. */
	ApiResponse<Object> getProviderReviews(ProviderReviewsRequestDto data);

	/** Provider: my own rating summary and latest reviews. */
	ApiResponse<Object> getMyRatings();
}
