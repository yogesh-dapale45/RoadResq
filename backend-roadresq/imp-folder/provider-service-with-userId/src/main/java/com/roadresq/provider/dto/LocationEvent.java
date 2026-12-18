package com.roadresq.provider.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** The message that travels through Kafka: "provider X is at (lat, lng) while working on request Y". */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class LocationEvent {

    private Long providerId;
    private Long requestId;
    private double latitude;
    private double longitude;
    private long timestamp;   // epoch milliseconds
}
