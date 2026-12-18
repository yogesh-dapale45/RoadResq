package com.roadresq.provider.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UpdateRadiusRequestDto {

    @NotNull(message = "Service radius is required")
    @DecimalMin(value = "1.0", message = "Service radius must be at least 1 km")
    @DecimalMax(value = "100.0", message = "Service radius must be at most 100 km")
    private Double serviceRadiusKm;
}
