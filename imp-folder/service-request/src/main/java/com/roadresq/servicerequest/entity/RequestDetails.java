package com.roadresq.servicerequest.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * Descriptive and snapshot data of a request, one row per request.
 * Later phases (work notes, final bill, rating, complaint) add their columns here.
 */
@Entity
@Table(name = "request_details")
@Getter @Setter @NoArgsConstructor
public class RequestDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Unique, so a request can have only one details row. */
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "request_id", nullable = false, unique = true)
    private ServiceRequest request;

    // ----- chosen service: snapshot of the catalogue at request time -----
    @Column(nullable = false, length = 100)
    private String serviceName;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal basePrice;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal visitingCharge;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal labourCharge;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal perKmCharge;

    // ----- vehicle details entered by the customer -----
    @Column(length = 20)
    private String vehicleRegistrationNumber;

    @Column(length = 50)
    private String vehicleBrand;

    @Column(length = 50)
    private String vehicleModel;

    @Column(length = 30)
    private String vehicleColor;

    // ----- breakdown info -----
    @Column(length = 255)
    private String address;

    @Column(length = 500)
    private String description;

    // ----- cancellation -----
    @Column(length = 255)
    private String cancelReason;
}
