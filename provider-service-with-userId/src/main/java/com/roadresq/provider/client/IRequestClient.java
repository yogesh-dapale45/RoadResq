package com.roadresq.provider.client;

import java.util.Collection;
import java.util.Set;

/** Calls to service-request. */
public interface IRequestClient {

	/**
	 * The logged-in provider's current job (ASSIGNED, ON_THE_WAY or IN_PROGRESS), or null if they have none.
	 * Throws ServiceUnavailableException if service-request cannot be reached.
	 */
	JobDto getMyActiveJob();

	/**
	 * One of the customer's own requests. Throws ResourceNotFoundException if it is not theirs.
	 * bearerToken = the customer's token, for callers that have no HTTP request (WebSocket);
	 * pass null to forward the token of the HTTP request being handled.
	 */
	JobDto getRequestAsCustomer(Long requestId, String bearerToken);

	/** Which of these providers (given by their USER ids, as service-request knows them) are busy with a job right now. */
	Set<Long> getBusyProviderIds(Collection<Long> providerUserIds);
}
