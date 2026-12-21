package com.roadresq.provider.client;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProviderReviewsDto {

	private Double average;                    // null when there are no reviews
	private long reviewCount;
	private Map<Integer, Long> distribution;   // 1..5 -> number of reviews
	private List<ReviewDto> reviews;           // newest first
}
