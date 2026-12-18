package com.roadresq.provider.dto;

import com.roadresq.provider.entity.ApprovalStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProviderFilterRequestDto {

    private ApprovalStatus status;   // optional; null returns all providers
}
