package com.roadresq.servicerequest.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * A customer's rating and feedback for one completed request (table request_reviews).
 * One review per request. It holds no customer name: providers and other customers see only the stars and the text.
 */
@Entity
@Table(name = "request_reviews",
		uniqueConstraints = @UniqueConstraint(name = "uk_review_request", columnNames = "request_id"),
		indexes = @Index(name = "idx_review_provider", columnList = "provider_user_id"))
@Getter @Setter @NoArgsConstructor
public class RequestReview {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "request_id", nullable = false)
	private Long requestId;

	@Column(name = "customer_id", nullable = false)
	private Long customerId;

	/** The provider's USER id: the same value as service_requests.provider_id. */
	@Column(name = "provider_user_id", nullable = false)
	private Long providerUserId;

	/** Copied from the request, so the review can be shown without loading the request. */
	@Column(nullable = false, length = 100)
	private String serviceName;

	/** 1 to 5 stars. */
	@Column(nullable = false)
	private Integer rating;

	@Column(name = "feedback", length = 500)
	private String comment;

	@CreationTimestamp
	private LocalDateTime createdAt;
}
