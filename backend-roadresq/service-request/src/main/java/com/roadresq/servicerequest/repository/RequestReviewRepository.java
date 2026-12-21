package com.roadresq.servicerequest.repository;

import com.roadresq.servicerequest.entity.RequestReview;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface RequestReviewRepository extends JpaRepository<RequestReview, Long> {

	Optional<RequestReview> findByRequestId(Long requestId);

	boolean existsByRequestId(Long requestId);

	/** Newest first; the Pageable limits how many. */
	List<RequestReview> findByProviderUserIdOrderByCreatedAtDesc(Long providerUserId, Pageable pageable);

	/** Average and number of reviews for several providers in one query. */
	@Query("select r.providerUserId as providerUserId, avg(r.rating) as average, count(r) as reviewCount "
			+ "from RequestReview r where r.providerUserId in :providerUserIds group by r.providerUserId")
	List<RatingSummaryView> summarize(@Param("providerUserIds") Collection<Long> providerUserIds);

	/** For one provider: how many 1-star, 2-star ... reviews. */
	@Query("select r.rating as rating, count(r) as total "
			+ "from RequestReview r where r.providerUserId = :providerUserId group by r.rating")
	List<RatingCountView> countByRating(@Param("providerUserId") Long providerUserId);
}
