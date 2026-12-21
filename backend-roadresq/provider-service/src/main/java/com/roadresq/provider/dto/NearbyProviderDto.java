package com.roadresq.provider.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/** An available provider as a customer sees them: first name basis, approximate position, no contact details. */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class NearbyProviderDto {

    private Long providerId;
    private String name;
    private double distanceKm;          // from the point the customer asked about
    private double serviceRadiusKm;     // how far this provider is willing to travel
    private double latitude;            // rounded to about 100 m
    private double longitude;
    private List<Long> serviceTypeIds;
    private Double averageRating;   // null = no reviews yet
    private long ratingCount;
}
