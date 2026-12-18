package com.roadresq.catalogue.dto;

import com.roadresq.catalogue.entity.VehicleType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ServiceFilterRequestDto {

    private VehicleType vehicleType;   // optional; null returns all active services
}