package com.roadresq.catalogue.repository;

import com.roadresq.catalogue.entity.ServiceType;
import com.roadresq.catalogue.entity.VehicleType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ServiceTypeRepository extends JpaRepository<ServiceType, Long> {

    boolean existsByNameIgnoreCaseAndVehicleType(String name, VehicleType vehicleType);

    boolean existsByNameIgnoreCaseAndVehicleTypeAndIdNot(String name, VehicleType vehicleType, Long id);

    List<ServiceType> findByActiveTrueOrderByNameAsc();

    List<ServiceType> findByActiveTrueAndVehicleTypeOrderByNameAsc(VehicleType vehicleType);
}
