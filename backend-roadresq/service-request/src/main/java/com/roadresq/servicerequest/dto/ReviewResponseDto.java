package com.roadresq.servicerequest.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ReviewResponseDto {

	private Long requestId;
	private String serviceName;
	private Integer rating;
	private String comment;
	private LocalDateTime createdAt;
}
