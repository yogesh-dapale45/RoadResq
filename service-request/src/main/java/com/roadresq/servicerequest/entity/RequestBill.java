package com.roadresq.servicerequest.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * The final bill of a completed request (table request_bills), one per request.
 * Every amount is stored, so the bill never changes even if catalogue prices change later.
 */
@Entity
@Table(name = "request_bills",
		uniqueConstraints = @UniqueConstraint(name = "uk_bill_request", columnNames = "request_id"))
@Getter @Setter @NoArgsConstructor
public class RequestBill {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "request_id", nullable = false)
	private Long requestId;

	@Column(nullable = false, precision = 10, scale = 2)
	private BigDecimal baseAmount;

	@Column(nullable = false, precision = 10, scale = 2)
	private BigDecimal visitingAmount;

	@Column(nullable = false, precision = 10, scale = 2)
	private BigDecimal labourAmount;

	@Column(nullable = false, precision = 8, scale = 2)
	private BigDecimal distanceKm;

	@Column(nullable = false, precision = 10, scale = 2)
	private BigDecimal distanceAmount;

	/** Extra charges entered by the provider (e.g. spare parts). */
	@Column(nullable = false, precision = 10, scale = 2)
	private BigDecimal extraAmount;

	@Column(length = 500)
	private String notes;

	@Column(nullable = false, precision = 12, scale = 2)
	private BigDecimal totalAmount;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 10)
	private PaymentStatus paymentStatus = PaymentStatus.UNPAID;

	private LocalDateTime paidAt;

	@CreationTimestamp
	private LocalDateTime createdAt;
}
