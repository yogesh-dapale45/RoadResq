package com.roadresq.provider.service;

import com.roadresq.provider.common.ApiResponse;
import com.roadresq.provider.dto.NearbyProviderRequestDto;

public interface INearbyProviderService {

	/** Available providers whose own service radius covers the given point. */
	ApiResponse<Object> getNearbyProviders(NearbyProviderRequestDto data);
}
