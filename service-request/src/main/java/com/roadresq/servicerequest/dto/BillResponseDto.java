package com.roadresq.servicerequest.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BillResponseDto {

	private Long requestId;
	private String serviceName;
	private BigDecimal baseAmount;
	private BigDecimal visitingAmount;
	private BigDecimal labourAmount;
	private BigDecimal distanceKm;
	private BigDecimal perKmRate;
	private BigDecimal distanceAmount;
	private BigDecimal extraAmount;
	private String notes;
	private BigDecimal totalAmount;
	private String paymentStatus;
	private LocalDateTime createdAt;
	private LocalDateTime paidAt;
}
