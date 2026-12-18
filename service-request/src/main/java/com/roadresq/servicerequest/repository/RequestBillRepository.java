package com.roadresq.servicerequest.repository;

import com.roadresq.servicerequest.entity.RequestBill;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RequestBillRepository extends JpaRepository<RequestBill, Long> {

	Optional<RequestBill> findByRequestId(Long requestId);
}
