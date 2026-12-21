package com.roadresq.provider.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProviderServicesRequestDto {

    @NotEmpty(message = "Select at least one service")
    @Size(max = 50, message = "You can select at most 50 services")
    private List<@NotNull(message = "Service id cannot be null") Long> serviceTypeIds;
}
