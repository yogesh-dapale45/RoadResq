package com.roadresq.servicerequest.service;

import com.roadresq.servicerequest.common.ApiResponse;
import com.roadresq.servicerequest.dto.CompleteRequestDto;
import com.roadresq.servicerequest.dto.ServiceRequestFilterDto;
import com.roadresq.servicerequest.dto.ServiceRequestIdDto;
import com.roadresq.servicerequest.dto.UpdateProgressRequestDto;

/** What a provider does with requests. Every method acts on the logged-in provider (id read from the JWT). */
public interface IProviderRequestService {

	/** Open requests this provider is eligible for, nearest first. */
	ApiResponse<Object> getNearbyRequests();

	/** First provider to call this for a SEARCHING request gets it. */
	ApiResponse<Object> acceptRequest(ServiceRequestIdDto data);

	/** Requests assigned to this provider, optionally filtered by status. */
	ApiResponse<Object> getMyJobs(ServiceRequestFilterDto data);

	/** ASSIGNED -> ON_THE_WAY -> IN_PROGRESS. */
	ApiResponse<Object> updateProgress(UpdateProgressRequestDto data);

	/** IN_PROGRESS -> COMPLETED and creates the final bill for the customer. */
	ApiResponse<Object> completeRequest(CompleteRequestDto data);
}
