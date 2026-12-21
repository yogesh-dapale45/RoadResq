package com.roadresq.provider.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ProviderProfileResponseDto {

    private Long providerId;   // the profile id: what the admin screens use
    private Long userId;       // the login account in user-service
    private String name;
    private String email;
    private String phone;
    private String approvalStatus;
    private String approvalReason;
    private boolean available;
    private Double serviceRadiusKm;
    private Double latitude;
    private Double longitude;
    private LocalDateTime lastLocationUpdate;
    private List<Long> serviceTypeIds;
    private LocalDateTime createdAt;
}
