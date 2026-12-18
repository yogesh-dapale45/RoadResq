package com.roadresq.servicerequest.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** What a provider sees about an open request. It deliberately has no customer information. */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class NearbyRequestDto {

    private Long id;
    private Long serviceTypeId;
    private String serviceName;
    private BigDecimal basePrice;
    private BigDecimal visitingCharge;
    private BigDecimal labourCharge;
    private BigDecimal perKmCharge;
    private VehicleDetailsDto vehicle;
    private BreakdownLocationDto location;
    private String description;
    private Double distanceKm;
    private LocalDateTime createdAt;
}
