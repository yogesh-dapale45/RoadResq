package com.roadresq.provider.client;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/** One review as returned by service-request. */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ReviewDto {

	private Long requestId;
	private String serviceName;
	private Integer rating;
	private String comment;
	private LocalDateTime createdAt;
}
