package com.roadresq.servicerequest.dto;

import com.roadresq.servicerequest.entity.VehicleType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Only vehicleType is mandatory, so a customer in a hurry can skip the rest. */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class VehicleDetailsDto {

    @NotNull(message = "Vehicle type is required")
    private VehicleType vehicleType;

    @Pattern(regexp = "^[A-Za-z0-9 -]{4,15}$", message = "Registration number must be 4 to 15 letters, digits, spaces or hyphens")
    private String registrationNumber;

    @Size(max = 50, message = "Brand must be at most 50 characters")
    private String brand;

    @Size(max = 50, message = "Model must be at most 50 characters")
    private String model;

    @Size(max = 30, message = "Color must be at most 30 characters")
    private String color;
}
