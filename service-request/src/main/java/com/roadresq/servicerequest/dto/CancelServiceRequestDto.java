package com.roadresq.servicerequest.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CancelServiceRequestDto {

    @NotNull(message = "Request id is required")
    private Long id;

    @Size(max = 255, message = "Reason must be at most 255 characters")
    private String reason;   // optional
}
