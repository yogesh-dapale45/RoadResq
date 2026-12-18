package com.roadresq.provider.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * One row = "this provider offers this catalogue service" (table provider_services).
 * serviceTypeId points to catalogue-service's service_types by plain number (no foreign key).
 */
@Entity
@Table(name = "provider_services",
        uniqueConstraints = @UniqueConstraint(name = "uk_provider_service", columnNames = {"provider_id", "service_type_id"}),
        indexes = @Index(name = "idx_offered_service_type", columnList = "service_type_id"))
@Getter @Setter @NoArgsConstructor
public class OfferedService {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** provider_profiles.provider_id (the profile's own id, NOT the user id). */
    @Column(name = "provider_id", nullable = false)
    private Long providerId;

    @Column(name = "service_type_id", nullable = false)
    private Long serviceTypeId;

    @CreationTimestamp
    private LocalDateTime createdAt;

    public OfferedService(Long providerId, Long serviceTypeId) {
        this.providerId = providerId;
        this.serviceTypeId = serviceTypeId;
    }
}
