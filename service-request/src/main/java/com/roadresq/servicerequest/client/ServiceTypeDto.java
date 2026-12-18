package com.roadresq.servicerequest.client;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/** The part of catalogue-service's response that this service needs. Unknown fields are ignored. */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ServiceTypeDto {

	private Long id;
	private String name;
	private String vehicleType;
	private BigDecimal basePrice;
	private BigDecimal visitingCharge;
	private BigDecimal labourCharge;
	private BigDecimal perKmCharge;
	private boolean active;
}
