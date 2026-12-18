package com.roadresq.servicerequest.entity;

/**
 * Life of a request. Only SEARCHING and CANCELLED are used by this phase;
 * the rest are set by the provider-matching, tracking and payment phases.
 */
public enum RequestStatus {
    SEARCHING,
    ASSIGNED,
    ON_THE_WAY,
    IN_PROGRESS,
    COMPLETED,
    CANCELLED,
    EXPIRED
}
