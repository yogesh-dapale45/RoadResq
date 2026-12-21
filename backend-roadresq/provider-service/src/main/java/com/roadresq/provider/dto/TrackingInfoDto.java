package com.roadresq.provider.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Everything the customer's tracking screen needs in one call (before the WebSocket delivers live points). */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TrackingInfoDto {

    private Long requestId;
    private String status;
    private Long providerId;
    private String providerName;
    private String providerPhone;
    private Double latitude;     // null when the provider's position is not known yet
    private Double longitude;
    private Long updatedAt;      // epoch milliseconds of that position
    private boolean live;        // true = real-time position, false = last saved position
    private Double averageRating;   // null = no reviews yet
    private long ratingCount;
}
