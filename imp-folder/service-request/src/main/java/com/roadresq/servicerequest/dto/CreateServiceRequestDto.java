package com.roadresq.servicerequest.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CreateServiceRequestDto {

    @NotNull(message = "Service id is required")
    private Long serviceTypeId;

    @NotNull(message = "Vehicle details are required")
    @Valid
    private VehicleDetailsDto vehicle;

    @NotNull(message = "Breakdown location is required")
    @Valid
    private BreakdownLocationDto location;

    @Size(max = 500, message = "Description must be at most 500 characters")
    private String description;
}
