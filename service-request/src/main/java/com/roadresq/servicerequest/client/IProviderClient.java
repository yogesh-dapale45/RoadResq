package com.roadresq.servicerequest.client;

/** Calls to provider-service. */
public interface IProviderClient {

	/**
	 * The logged-in provider's own working profile (approval, availability, location, radius, services).
	 * Throws ServiceUnavailableException if provider-service cannot be reached.
	 */
	ProviderProfileDto getMyProfile();
}
