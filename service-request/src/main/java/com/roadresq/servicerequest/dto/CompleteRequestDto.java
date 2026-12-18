package com.roadresq.servicerequest.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CompleteRequestDto {

	@NotNull(message = "Request id is required")
	private Long id;

	/** Optional: charges beyond the standard ones, e.g. spare parts. */
	@DecimalMin(value = "0.00", message = "Extra charges cannot be negative")
	@DecimalMax(value = "50000.00", message = "Extra charges cannot be more than 50000")
	@Digits(integer = 8, fraction = 2, message = "Extra charges must have at most 2 decimal places")
	private BigDecimal extraCharges;

	/** Required when extraCharges is above 0: tells the customer what the extra money is for. */
	@Size(max = 500, message = "Notes must be at most 500 characters")
	private String notes;
}
