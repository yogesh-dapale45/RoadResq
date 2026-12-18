package com.roadresq.provider.service;

import com.roadresq.provider.common.ApiResponse;
import com.roadresq.provider.dto.ProviderApprovalRequestDto;
import com.roadresq.provider.dto.ProviderFilterRequestDto;
import com.roadresq.provider.dto.ProviderIdRequestDto;

/** What an admin does to providers. */
public interface IAdminProviderService {

	ApiResponse<Object> getProviders(ProviderFilterRequestDto data);

	ApiResponse<Object> getProvider(ProviderIdRequestDto data);

	ApiResponse<Object> changeApprovalStatus(ProviderApprovalRequestDto data);
}
