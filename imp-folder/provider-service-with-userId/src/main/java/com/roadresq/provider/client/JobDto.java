package com.roadresq.provider.client;

import com.fasterxml.jackson.annotation.JsonProperty;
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
	/** service-request calls this "providerId" in its JSON; it is the provider's USER id (the id in their token). */
	@JsonProperty("providerId")
	private Long providerUserId;
}
