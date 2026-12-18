package com.roadresq.servicerequest.dto;

import com.roadresq.servicerequest.entity.RequestStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ServiceRequestFilterDto {

    private RequestStatus status;   // optional; null returns all of the customer's requests
}
