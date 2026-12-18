package com.roadresq.provider.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * A provider's working profile: approval, availability, location and radius.
 * providerId is the provider's id in user-service (plain number, no foreign key).
 * name/email/phone are copied from user-service when the profile is first created.
 */
@Entity
@Table(name = "provider_profiles",
        indexes = @Index(name = "idx_profile_status", columnList = "approval_status"))
@Getter @Setter @NoArgsConstructor
public class ProviderProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "provider_id", nullable = false, unique = true)
    private Long providerId;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 150)
    private String email;

    @Column(length = 15)
    private String phone;

    @Enumerated(EnumType.STRING)
    @Column(name = "approval_status", nullable = false, length = 20)
    private ApprovalStatus approvalStatus = ApprovalStatus.PENDING;

    @Column(length = 255)
    private String approvalReason;

    @Column(nullable = false)
    private boolean available = false;

    @Column(nullable = false)
    private Double serviceRadiusKm = 10.0;

    private Double latitude;

    private Double longitude;

    private LocalDateTime lastLocationUpdate;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}
