package com.roadresq.catalogue.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ServiceStatusRequestDto {

    @NotNull(message = "Service id is required")
    private Long id;

    @NotNull(message = "Active flag is required")
    private Boolean active;
}