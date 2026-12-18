package com.roadresq.servicerequest.mapper;

import com.roadresq.servicerequest.client.ServiceTypeDto;
import com.roadresq.servicerequest.dto.BreakdownLocationDto;
import com.roadresq.servicerequest.dto.CreateServiceRequestDto;
import com.roadresq.servicerequest.dto.NearbyRequestDto;
import com.roadresq.servicerequest.dto.ServiceRequestResponseDto;
import com.roadresq.servicerequest.dto.VehicleDetailsDto;
import com.roadresq.servicerequest.entity.RequestDetails;
import com.roadresq.servicerequest.entity.RequestStatus;
import com.roadresq.servicerequest.entity.ServiceRequest;
import org.springframework.stereotype.Component;

@Component
public class ServiceRequestMapper {

    /** Builds the request row and its details row from the payload and the catalogue's service data. */
    public ServiceRequest toEntity(Long customerId, CreateServiceRequestDto dto, ServiceTypeDto service) {
        VehicleDetailsDto vehicle = dto.getVehicle();

        ServiceRequest request = new ServiceRequest();
        request.setCustomerId(customerId);
        request.setServiceTypeId(service.getId());
        request.setVehicleType(vehicle.getVehicleType());
        request.setLatitude(dto.getLocation().getLatitude());
        request.setLongitude(dto.getLocation().getLongitude());
        request.setStatus(RequestStatus.SEARCHING);

        RequestDetails details = new RequestDetails();
        details.setServiceName(service.getName());
        details.setBasePrice(service.getBasePrice());
        details.setVisitingCharge(service.getVisitingCharge());
        details.setLabourCharge(service.getLabourCharge());
        details.setPerKmCharge(service.getPerKmCharge());
        details.setVehicleRegistrationNumber(normalizeRegistration(vehicle.getRegistrationNumber()));
        details.setVehicleBrand(trimOrNull(vehicle.getBrand()));
        details.setVehicleModel(trimOrNull(vehicle.getModel()));
        details.setVehicleColor(trimOrNull(vehicle.getColor()));
        details.setAddress(trimOrNull(dto.getLocation().getAddress()));
        details.setDescription(trimOrNull(dto.getDescription()));

        request.attachDetails(details);
        return request;
    }

    public ServiceRequestResponseDto toResponseDto(ServiceRequest r) {
        RequestDetails d = r.getDetails();
        return ServiceRequestResponseDto.builder()
                .id(r.getId())
                .status(r.getStatus().name())
                .serviceTypeId(r.getServiceTypeId())
                .serviceName(d.getServiceName())
                .basePrice(d.getBasePrice())
                .visitingCharge(d.getVisitingCharge())
                .labourCharge(d.getLabourCharge())
                .perKmCharge(d.getPerKmCharge())
                .vehicle(new VehicleDetailsDto(
                        r.getVehicleType(),
                        d.getVehicleRegistrationNumber(),
                        d.getVehicleBrand(),
                        d.getVehicleModel(),
                        d.getVehicleColor()))
                .location(new BreakdownLocationDto(r.getLatitude(), r.getLongitude(), d.getAddress()))
                .description(d.getDescription())
                .providerId(r.getProviderId())
                .cancelReason(d.getCancelReason())
                .assignedAt(r.getAssignedAt())
                .completedAt(r.getCompletedAt())
                .createdAt(r.getCreatedAt())
                .updatedAt(r.getUpdatedAt())
                .build();
    }

    /** The provider's view of an open request, with the distance from the provider (rounded to 2 decimals). */
    public NearbyRequestDto toNearbyDto(ServiceRequest r, double distanceKm) {
        RequestDetails d = r.getDetails();
        return NearbyRequestDto.builder()
                .id(r.getId())
                .serviceTypeId(r.getServiceTypeId())
                .serviceName(d.getServiceName())
                .basePrice(d.getBasePrice())
                .visitingCharge(d.getVisitingCharge())
                .labourCharge(d.getLabourCharge())
                .perKmCharge(d.getPerKmCharge())
                .vehicle(new VehicleDetailsDto(
                        r.getVehicleType(),
                        d.getVehicleRegistrationNumber(),
                        d.getVehicleBrand(),
                        d.getVehicleModel(),
                        d.getVehicleColor()))
                .location(new BreakdownLocationDto(r.getLatitude(), r.getLongitude(), d.getAddress()))
                .description(d.getDescription())
                .distanceKm(Math.round(distanceKm * 100.0) / 100.0)
                .createdAt(r.getCreatedAt())
                .build();
    }

    /** "mh 12-ab 1234" -> "MH12AB1234"; blank -> null. */
    public static String normalizeRegistration(String registration) {
        if (registration == null || registration.isBlank()) {
            return null;
        }
        return registration.replaceAll("[\\s-]", "").toUpperCase();
    }

    public static String trimOrNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
