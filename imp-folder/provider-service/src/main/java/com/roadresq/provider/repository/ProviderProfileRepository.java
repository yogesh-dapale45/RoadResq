package com.roadresq.provider.repository;

import com.roadresq.provider.entity.ApprovalStatus;
import com.roadresq.provider.entity.ProviderProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;

import java.util.List;
import java.util.Optional;

public interface ProviderProfileRepository extends JpaRepository<ProviderProfile, Long> {

    Optional<ProviderProfile> findByProviderId(Long providerId);

    List<ProviderProfile> findAllByOrderByCreatedAtDesc();

    List<ProviderProfile> findByApprovalStatusOrderByCreatedAtDesc(ApprovalStatus status);

    /** Approved, available providers with a recent location, inside a square area. */
    @Query("select p from ProviderProfile p "
            + "where p.approvalStatus = :status and p.available = true "
            + "and p.lastLocationUpdate >= :since "
            + "and p.latitude between :minLat and :maxLat "
            + "and p.longitude between :minLng and :maxLng")
    List<ProviderProfile> findAvailableInArea(@Param("status") ApprovalStatus status,
                                              @Param("since") LocalDateTime since,
                                              @Param("minLat") double minLat,
                                              @Param("maxLat") double maxLat,
                                              @Param("minLng") double minLng,
                                              @Param("maxLng") double maxLng);
}
