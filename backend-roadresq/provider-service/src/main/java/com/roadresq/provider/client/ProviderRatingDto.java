package com.roadresq.provider.client;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Average rating of one provider. providerId here is the provider's USER id (how service-request knows them). */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProviderRatingDto {

	private Long providerId;
	private Double average;
	private long reviewCount;
}
