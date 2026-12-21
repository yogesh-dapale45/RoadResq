package com.roadresq.servicerequest.repository;

/** One row of "how many reviews gave this many stars" (see RequestReviewRepository.countByRating). */
public interface RatingCountView {

	Integer getRating();

	Long getTotal();
}
