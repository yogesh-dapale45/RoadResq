package com.roadresq.provider.dto;

import com.roadresq.provider.entity.ApprovalStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProviderApprovalRequestDto {

    @NotNull(message = "Provider id is required")
    private Long providerId;

    @NotNull(message = "Status is required")
    private ApprovalStatus status;   // APPROVED, REJECTED or SUSPENDED

    @Size(max = 255, message = "Reason must be at most 255 characters")
    private String reason;           // required for REJECTED and SUSPENDED
}
