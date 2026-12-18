package com.roadresq.provider.mapper;

import com.roadresq.provider.dto.ProviderProfileResponseDto;
import com.roadresq.provider.entity.ProviderProfile;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ProviderMapper {

    public ProviderProfileResponseDto toProfileDto(ProviderProfile p, List<Long> serviceTypeIds) {
        return ProviderProfileResponseDto.builder()
                .providerId(p.getProviderId())
                .userId(p.getUserId())
                .name(p.getName())
                .email(p.getEmail())
                .phone(p.getPhone())
                .approvalStatus(p.getApprovalStatus().name())
                .approvalReason(p.getApprovalReason())
                .available(p.isAvailable())
                .serviceRadiusKm(p.getServiceRadiusKm())
                .latitude(p.getLatitude())
                .longitude(p.getLongitude())
                .lastLocationUpdate(p.getLastLocationUpdate())
                .serviceTypeIds(serviceTypeIds)
                .createdAt(p.getCreatedAt())
                .build();
    }
}
