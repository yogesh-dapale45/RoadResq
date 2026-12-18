package com.roadresq.servicerequest.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ServiceRequestIdDto {

    @NotNull(message = "Request id is required")
    private Long id;
}
