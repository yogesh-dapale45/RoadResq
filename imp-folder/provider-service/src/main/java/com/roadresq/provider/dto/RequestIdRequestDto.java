package com.roadresq.provider.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RequestIdRequestDto {

    @NotNull(message = "Request id is required")
    private Long requestId;
}
