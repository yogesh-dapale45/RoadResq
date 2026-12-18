package com.roadresq.provider.client;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** A job as returned by service-request. Unknown fields are ignored. */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class JobDto {

	private Long id;
	private String status;
	private Long providerId;
}
