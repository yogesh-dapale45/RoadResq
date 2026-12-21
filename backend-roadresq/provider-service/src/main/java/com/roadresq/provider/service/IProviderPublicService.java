package com.roadresq.provider.service;

import com.roadresq.provider.common.ApiResponse;
import com.roadresq.provider.dto.ProviderIdRequestDto;

public interface IProviderPublicService {

	/** A provider as customers see them: name, services, radius, rating and recent reviews. Approved providers only. */
	ApiResponse<Object> getPublicProfile(ProviderIdRequestDto data);
}
