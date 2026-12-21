package com.roadresq.servicerequest.service;

import com.roadresq.servicerequest.common.ApiResponse;
import com.roadresq.servicerequest.dto.CancelServiceRequestDto;
import com.roadresq.servicerequest.dto.CreateServiceRequestDto;
import com.roadresq.servicerequest.dto.ProviderIdsRequestDto;
import com.roadresq.servicerequest.dto.ServiceRequestFilterDto;
import com.roadresq.servicerequest.dto.ServiceRequestIdDto;

/** Every method acts on the logged-in customer: the id is read from the JWT inside the implementation. */
public interface IServiceRequestService {

	ApiResponse<Object> createRequest(CreateServiceRequestDto data);

	ApiResponse<Object> getRequestById(ServiceRequestIdDto data);

	ApiResponse<Object> getMyRequests(ServiceRequestFilterDto data);

	ApiResponse<Object> cancelRequest(CancelServiceRequestDto data);

	/** Of the given provider ids, the ones that are busy with a job right now. Used for "available providers near me". */
	ApiResponse<Object> getBusyProviders(ProviderIdsRequestDto data);

	ApiResponse<Object> getBill(ServiceRequestIdDto data);

}
