package com.roadresq.servicerequest.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProviderIdsRequestDto {

	@NotEmpty(message = "Provider ids are required")
	@Size(max = 200, message = "At most 200 provider ids")
	private List<@NotNull(message = "Provider id cannot be null") Long> providerIds;
}
