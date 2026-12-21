package com.roadresq.provider.repository;

import com.roadresq.provider.entity.OfferedService;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface OfferedServiceRepository extends JpaRepository<OfferedService, Long> {

    List<OfferedService> findByProviderId(Long providerId);

    List<OfferedService> findByProviderIdIn(Collection<Long> providerIds);

    boolean existsByProviderId(Long providerId);
}
