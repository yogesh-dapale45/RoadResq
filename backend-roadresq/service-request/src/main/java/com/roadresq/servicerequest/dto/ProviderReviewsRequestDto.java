package com.roadresq.servicerequest.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProviderReviewsRequestDto {

	@NotNull(message = "Provider id is required")
	private Long providerId;   // the provider's USER id

	private Integer limit;     // optional, 1 to 50, default 10
}
