package com.roadresq.provider.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProviderIdRequestDto {

    @NotNull(message = "Provider id is required")
    private Long providerId;
}
