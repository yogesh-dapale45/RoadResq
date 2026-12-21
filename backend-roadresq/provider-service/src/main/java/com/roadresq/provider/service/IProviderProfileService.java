package com.roadresq.provider.service;

import com.roadresq.provider.common.ApiResponse;
import com.roadresq.provider.dto.ProviderAvailabilityRequestDto;
import com.roadresq.provider.dto.ProviderLocationRequestDto;
import com.roadresq.provider.dto.ProviderServicesRequestDto;
import com.roadresq.provider.dto.UpdateRadiusRequestDto;

/**
 * What a provider does for themselves.
 * Every method acts on the logged-in provider: the id is read from the JWT inside the implementation.
 */
public interface IProviderProfileService {

	/** Also creates the profile the first time a provider calls it. */
	ApiResponse<Object> getMyProfile();

	ApiResponse<Object> updateRadius(UpdateRadiusRequestDto data);

	ApiResponse<Object> updateServices(ProviderServicesRequestDto data);

	ApiResponse<Object> updateLocation(ProviderLocationRequestDto data);

	ApiResponse<Object> setAvailability(ProviderAvailabilityRequestDto data);
}
