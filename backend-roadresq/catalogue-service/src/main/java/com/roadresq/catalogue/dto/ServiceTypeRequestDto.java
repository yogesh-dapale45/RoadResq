package com.roadresq.catalogue.dto;

import com.roadresq.catalogue.entity.VehicleType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ServiceTypeRequestDto {


    private Long id;

    @NotBlank(message = "Service name is required")
    @Size(max = 100, message = "Service name must be at most 100 characters")
    private String name;

    @Size(max = 500, message = "Description must be at most 500 characters")
    private String description;

    @NotNull(message = "Vehicle type is required")
    private VehicleType vehicleType;

    @NotNull(message = "Base price is required")
    @DecimalMin(value = "0.0", message = "Base price cannot be negative")
    @Digits(integer = 8, fraction = 2, message = "Base price must have at most 2 decimal places")
    private BigDecimal basePrice;

    @NotNull(message = "Visiting charge is required")
    @DecimalMin(value = "0.0", message = "Visiting charge cannot be negative")
    @Digits(integer = 8, fraction = 2, message = "Visiting charge must have at most 2 decimal places")
    private BigDecimal visitingCharge;

    @NotNull(message = "Labour charge is required")
    @DecimalMin(value = "0.0", message = "Labour charge cannot be negative")
    @Digits(integer = 8, fraction = 2, message = "Labour charge must have at most 2 decimal places")
    private BigDecimal labourCharge;

    @NotNull(message = "Per-km charge is required")
    @DecimalMin(value = "0.0", message = "Per-km charge cannot be negative")
    @Digits(integer = 8, fraction = 2, message = "Per-km charge must have at most 2 decimal places")
    private BigDecimal perKmCharge;
}
