package com.roadresq.catalogue.service.impl;

import com.roadresq.catalogue.common.ApiResponse;
import com.roadresq.catalogue.common.Constants;
import com.roadresq.catalogue.dto.*;
import com.roadresq.catalogue.entity.ServiceType;
import com.roadresq.catalogue.entity.VehicleType;
import com.roadresq.catalogue.exception.ApiException;
import com.roadresq.catalogue.repository.ServiceTypeRepository;
import com.roadresq.catalogue.service.ServiceTypeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ServiceTypeServiceImpl implements ServiceTypeService {

    private static final String NOT_FOUND = "Service not found";

    private final ServiceTypeRepository serviceTypeRepository;

    @Override
    @Transactional
    public ApiResponse<Object> createServiceType(ServiceTypeRequestDto dto) {
        log.info("ServiceTypeServiceImpl : Inside createServiceType()");
        String name = dto.getName().trim();

        if (serviceTypeRepository.existsByNameIgnoreCaseAndVehicleType(name, dto.getVehicleType())) {
            throw new ApiException(HttpStatus.CONFLICT, "Service already exists for this vehicle type");
        }

        ServiceType entity = new ServiceType();
        applyRequest(entity, dto);
        entity = serviceTypeRepository.save(entity);

        return ApiResponse.builder()
                .message("Service created successfully")
                .status(Constants.SUCCESS)
                .statusCode(HttpStatus.CREATED.value())
                .success(true)
                .data(toResponseDto(entity))
                .build();
    }

    @Override
    @Transactional
    public ApiResponse<Object> updateServiceType(ServiceTypeRequestDto dto) {
        log.info("ServiceTypeServiceImpl : Inside updateServiceType()");

        if (dto.getId() == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Service id is required");
        }

        ServiceType entity = serviceTypeRepository.findById(dto.getId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, NOT_FOUND));

        if (serviceTypeRepository.existsByNameIgnoreCaseAndVehicleTypeAndIdNot(
                dto.getName().trim(), dto.getVehicleType(), dto.getId())) {
            throw new ApiException(HttpStatus.CONFLICT, "Service already exists for this vehicle type");
        }

        applyRequest(entity, dto);
        entity = serviceTypeRepository.save(entity);

        return ApiResponse.builder()
                .message("Service updated successfully")
                .status(Constants.SUCCESS)
                .statusCode(HttpStatus.OK.value())
                .success(true)
                .data(toResponseDto(entity))
                .build();
    }

    @Override
    @Transactional
    public ApiResponse<Object> changeServiceStatus(ServiceStatusRequestDto dto) {
        log.info("ServiceTypeServiceImpl : Inside changeServiceStatus()");

        ServiceType entity = serviceTypeRepository.findById(dto.getId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, NOT_FOUND));
        entity.setActive(dto.getActive());
        entity = serviceTypeRepository.save(entity);

        return ApiResponse.builder()
                .message(dto.getActive() ? "Service activated successfully" : "Service deactivated successfully")
                .status(Constants.SUCCESS)
                .statusCode(HttpStatus.OK.value())
                .success(true)
                .data(toResponseDto(entity))
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public ApiResponse<Object> getServiceTypeById(ServiceIdRequestDto dto) {
        log.info("ServiceTypeServiceImpl : Inside getServiceTypeById()");

        ServiceType entity = serviceTypeRepository.findById(dto.getId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, NOT_FOUND));

        return ApiResponse.builder()
                .message("Service fetched successfully")
                .status(Constants.SUCCESS)
                .statusCode(HttpStatus.OK.value())
                .success(true)
                .data(toResponseDto(entity))
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public ApiResponse<Object> getActiveServiceTypes(ServiceFilterRequestDto dto) {
        log.info("ServiceTypeServiceImpl : Inside getActiveServiceTypes()");

        VehicleType vehicleType = (dto == null) ? null : dto.getVehicleType();

        List<ServiceType> list = (vehicleType == null)
                ? serviceTypeRepository.findByActiveTrueOrderByNameAsc()
                : serviceTypeRepository.findByActiveTrueAndVehicleTypeOrderByNameAsc(vehicleType);

        return ApiResponse.builder()
                .message("Services fetched successfully")
                .status(Constants.SUCCESS)
                .statusCode(HttpStatus.OK.value())
                .success(true)
                .data(list.stream().map(this::toResponseDto).toList())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public ApiResponse<Object> getAllServiceTypes() {
        log.info("ServiceTypeServiceImpl : Inside getAllServiceTypes()");

        List<ServiceType> list = serviceTypeRepository.findAll(Sort.by("vehicleType", "name"));

        return ApiResponse.builder()
                .message("Services fetched successfully")
                .status(Constants.SUCCESS)
                .statusCode(HttpStatus.OK.value())
                .success(true)
                .data(list.stream().map(this::toResponseDto).toList())
                .build();
    }

    // ---------- helpers ----------

    private void applyRequest(ServiceType entity, ServiceTypeRequestDto dto) {
        entity.setName(dto.getName().trim());
        entity.setDescription(dto.getDescription() == null ? null : dto.getDescription().trim());
        entity.setVehicleType(dto.getVehicleType());
        entity.setBasePrice(dto.getBasePrice());
        entity.setVisitingCharge(dto.getVisitingCharge());
        entity.setLabourCharge(dto.getLabourCharge());
        entity.setPerKmCharge(dto.getPerKmCharge());
    }

    private ServiceTypeResponseDto toResponseDto(ServiceType e) {
        return new ServiceTypeResponseDto(
                e.getId(),
                e.getName(),
                e.getDescription(),
                e.getVehicleType().name(),
                e.getBasePrice(),
                e.getVisitingCharge(),
                e.getLabourCharge(),
                e.getPerKmCharge(),
                e.isActive(),
                e.getCreatedAt(),
                e.getUpdatedAt());
    }
}
