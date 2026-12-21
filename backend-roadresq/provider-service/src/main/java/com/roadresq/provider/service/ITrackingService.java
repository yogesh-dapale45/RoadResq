package com.roadresq.provider.service;

import com.roadresq.provider.common.ApiResponse;
import com.roadresq.provider.dto.ProviderLocationRequestDto;
import com.roadresq.provider.dto.RequestIdRequestDto;

public interface ITrackingService {

	/** Provider (logged in): "I am here". Saved now and then, and broadcast live while they have a job. */
	ApiResponse<Object> shareLocation(ProviderLocationRequestDto data);

	/** Customer (logged in): where is the provider of my request? */
	ApiResponse<Object> getProviderLocation(RequestIdRequestDto data);
}
