package com.roadresq.catalogue.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ServiceTypeResponseDto {

    private Long id;
    private String name;
    private String description;
    private String vehicleType;
    private BigDecimal basePrice;
    private BigDecimal visitingCharge;
    private BigDecimal labourCharge;
    private BigDecimal perKmCharge;
    private boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
