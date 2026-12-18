package com.roadresq.provider.client;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Sent to catalogue-service. A null vehicleType means "all active services". */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ServiceFilterDto {

	private String vehicleType;
}
