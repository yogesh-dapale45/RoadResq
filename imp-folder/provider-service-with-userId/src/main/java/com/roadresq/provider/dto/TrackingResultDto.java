package com.roadresq.provider.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Answer to a provider's location ping: is the customer being able to see it live? */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class TrackingResultDto {

    private boolean tracking;   // true when the provider has an active job and the position was broadcast
    private Long requestId;
}
