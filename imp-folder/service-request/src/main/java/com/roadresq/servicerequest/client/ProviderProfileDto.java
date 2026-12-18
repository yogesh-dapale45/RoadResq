package com.roadresq.servicerequest.client;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/** The part of provider-service's profile that matching needs. Unknown fields are ignored. */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProviderProfileDto {

    private Long providerId;
    private String approvalStatus;
    private boolean available;
    private Double serviceRadiusKm;
    private Double latitude;
    private Double longitude;
    private LocalDateTime lastLocationUpdate;
    private List<Long> serviceTypeIds;
}
