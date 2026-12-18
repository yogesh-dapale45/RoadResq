package com.roadresq.servicerequest.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ServiceRequestResponseDto {

    private Long id;
    private String status;

    private Long serviceTypeId;
    private String serviceName;
    private BigDecimal basePrice;
    private BigDecimal visitingCharge;
    private BigDecimal labourCharge;
    private BigDecimal perKmCharge;

    private VehicleDetailsDto vehicle;
    private BreakdownLocationDto location;
    private String description;

    private Long providerId;
    private String cancelReason;

    private LocalDateTime assignedAt;
    private LocalDateTime completedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
