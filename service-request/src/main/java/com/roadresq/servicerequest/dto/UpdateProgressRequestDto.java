package com.roadresq.servicerequest.dto;

import com.roadresq.servicerequest.entity.RequestStatus;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UpdateProgressRequestDto {

    @NotNull(message = "Request id is required")
    private Long id;

    @NotNull(message = "Status is required")
    private RequestStatus status;   // ON_THE_WAY or IN_PROGRESS
}
