package com.roadresq.servicerequest.repository;

/** One row of "average rating per provider" (see RequestReviewRepository.summarize). */
public interface RatingSummaryView {

	Long getProviderUserId();

	Double getAverage();

	Long getReviewCount();
}
