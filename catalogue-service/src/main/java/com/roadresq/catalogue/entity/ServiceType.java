package com.roadresq.catalogue.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** One row = one service for one vehicle type, e.g. "Puncture Repair" for CAR. */
@Entity
@Table(name = "service_types",
        uniqueConstraints = @UniqueConstraint(name = "uk_service_name_vehicle", columnNames = {"name", "vehicle_type"}))
@Getter @Setter @NoArgsConstructor
public class ServiceType {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(length = 500)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "vehicle_type", nullable = false, length = 20)
    private VehicleType vehicleType;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal basePrice;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal visitingCharge;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal labourCharge;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal perKmCharge;

    @Column(nullable = false)
    private boolean active = true;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}
