package com.roadresq.provider.client;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** The part of catalogue-service's response that this service needs. Unknown fields are ignored. */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ServiceTypeDto {

	private Long id;
	private String name;
	private String vehicleType;
}
