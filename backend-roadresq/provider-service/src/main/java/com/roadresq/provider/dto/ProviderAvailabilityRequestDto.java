package com.roadresq.provider.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProviderAvailabilityRequestDto {

    @NotNull(message = "Available flag is required")
    private Boolean available;
}
