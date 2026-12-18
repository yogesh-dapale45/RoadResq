package com.roadresq.servicerequest.client;

/** Calls to catalogue-service. */
public interface ICatalogueClient {

	/**
	 * Fetches one service from the catalogue.
	 * Throws ResourceNotFoundException if it does not exist,
	 * ServiceUnavailableException if catalogue-service cannot be reached.
	 */
	ServiceTypeDto getServiceById(Long serviceTypeId);
}
