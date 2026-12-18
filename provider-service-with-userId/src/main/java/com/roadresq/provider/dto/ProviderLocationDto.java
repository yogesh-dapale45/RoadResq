package com.roadresq.provider.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** What the customer's browser receives over the WebSocket. */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProviderLocationDto {

    private Long requestId;
    private Long providerId;
    private double latitude;
    private double longitude;
    private long updatedAt;   // epoch milliseconds
}
