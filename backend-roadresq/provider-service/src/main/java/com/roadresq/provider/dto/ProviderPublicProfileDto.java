package com.roadresq.provider.dto;

import com.roadresq.provider.client.ReviewDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/** What a customer may see about a provider: no phone, no email, no exact position. */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ProviderPublicProfileDto {

	private Long providerId;
	private String name;
	private LocalDateTime memberSince;
	private Double serviceRadiusKm;
	private List<Long> serviceTypeIds;
	private Double averageRating;          // null = no reviews yet
	private long ratingCount;
	private Map<Integer, Long> distribution;   // 1..5 -> number of reviews
	private List<ReviewDto> reviews;           // newest first
}
