package com.roadresq.provider.client;

import java.util.List;

/** Calls to catalogue-service. */
public interface ICatalogueClient {

	/**
	 * All currently active services in the catalogue.
	 * Throws ServiceUnavailableException if catalogue-service cannot be reached.
	 */
	List<ServiceTypeDto> getActiveServices();
}
