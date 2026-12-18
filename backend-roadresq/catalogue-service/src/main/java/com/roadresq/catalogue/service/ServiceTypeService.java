package com.roadresq.catalogue.service;

import com.roadresq.catalogue.common.ApiResponse;
import com.roadresq.catalogue.dto.ServiceFilterRequestDto;
import com.roadresq.catalogue.dto.ServiceIdRequestDto;
import com.roadresq.catalogue.dto.ServiceStatusRequestDto;
import com.roadresq.catalogue.dto.ServiceTypeRequestDto;
import com.roadresq.catalogue.entity.VehicleType;

public interface ServiceTypeService {

    ApiResponse<Object> createServiceType(ServiceTypeRequestDto dto);

    ApiResponse<Object> updateServiceType(ServiceTypeRequestDto dto);

    ApiResponse<Object> changeServiceStatus(ServiceStatusRequestDto dto);

    ApiResponse<Object> getServiceTypeById(ServiceIdRequestDto dto);

    ApiResponse<Object> getActiveServiceTypes(ServiceFilterRequestDto dto);

    ApiResponse<Object> getAllServiceTypes();
}