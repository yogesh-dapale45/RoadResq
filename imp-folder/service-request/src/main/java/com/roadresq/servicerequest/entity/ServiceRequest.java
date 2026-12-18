package com.roadresq.servicerequest.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * Lean "lifecycle" row: who asked, for what, where, and what state it is in.
 * This is the table that provider matching and the first-to-accept update will hit,
 * so it only holds what those queries need. Descriptive data lives in RequestDetails.
 *
 * customerId / providerId / serviceTypeId are plain numbers (no foreign keys) because
 * those tables belong to other services.
 */
@Entity
@Table(name = "service_requests", indexes = {
        @Index(name = "idx_request_customer", columnList = "customer_id"),
        @Index(name = "idx_request_status", columnList = "status")
})
@Getter @Setter @NoArgsConstructor
public class ServiceRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "customer_id", nullable = false)
    private Long customerId;

    /** Set when a provider accepts (next phase). */
    @Column(name = "provider_id")
    private Long providerId;

    @Column(name = "service_type_id", nullable = false)
    private Long serviceTypeId;

    /** Kept here (not in details) because matching filters on it. */
    @Enumerated(EnumType.STRING)
    @Column(name = "vehicle_type", nullable = false, length = 20)
    private VehicleType vehicleType;

    /** Kept here because matching computes distance from it. */
    @Column(nullable = false)
    private Double latitude;

    @Column(nullable = false)
    private Double longitude;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private RequestStatus status = RequestStatus.SEARCHING;

    /** Straight-line distance from the provider to the customer when the provider accepted. Used for the bill. */
    private Double providerDistanceKm;

    private LocalDateTime assignedAt;

    private LocalDateTime completedAt;

    private LocalDateTime cancelledAt;

    /** Guards against two changes overwriting each other (e.g. customer cancels while a provider accepts). */
    @Version
    private long version;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    @Setter(AccessLevel.NONE)
    @OneToOne(mappedBy = "request", cascade = CascadeType.ALL, fetch = FetchType.LAZY, optional = false)
    private RequestDetails details;

    /** Links both sides so saving the request also saves its details. */
    public void attachDetails(RequestDetails details) {
        this.details = details;
        details.setRequest(this);
    }
}
