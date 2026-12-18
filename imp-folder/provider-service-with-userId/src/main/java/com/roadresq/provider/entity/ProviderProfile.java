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
 *
 * providerId : this profile's own id; "the provider" inside provider-service (provider_services points to it).
 * userId     : the provider's account in user-service (users.user_id). A plain number: no database
 *              foreign key across services. It is also the id inside the provider's login token.
 * name/email/phone are copied from user-service when the profile is first created.
 */
@Entity
@Table(name = "provider_profiles",
        indexes = @Index(name = "idx_profile_status", columnList = "approval_status"))
@Getter @Setter @NoArgsConstructor
public class ProviderProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "provider_id")
    private Long providerId;

    @Column(name = "user_id", nullable = false, unique = true)
    private Long userId;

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
