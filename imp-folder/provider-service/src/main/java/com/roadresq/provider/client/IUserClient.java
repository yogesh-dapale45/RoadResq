package com.roadresq.provider.client;

/** Calls to user-service. */
public interface IUserClient {

	/**
	 * The logged-in provider's own name/email/phone.
	 * Throws ResourceNotFoundException if the account does not exist,
	 * ServiceUnavailableException if user-service cannot be reached.
	 */
	UserProfileDto getMyProviderProfile();
}
