package com.roadresq.servicerequest.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/** A provider's rating summary plus the latest reviews. */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProviderReviewsDto {

	private Double average;                    // null when there are no reviews yet
	private long reviewCount;
	private Map<Integer, Long> distribution;   // 1..5 -> how many reviews gave that many stars
	private List<ReviewResponseDto> reviews;   // newest first
}
