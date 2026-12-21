package com.roadresq.servicerequest.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Average rating of one provider. providerId is the provider's USER id, as everywhere in service-request. */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProviderRatingDto {

	private Long providerId;
	private Double average;     // one decimal, e.g. 4.6
	private long reviewCount;
}
