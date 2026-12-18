package com.roadresq.catalogue.controller;

import com.roadresq.catalogue.common.ApiResponse;
import com.roadresq.catalogue.dto.ServiceFilterRequestDto;
import com.roadresq.catalogue.dto.ServiceIdRequestDto;
import com.roadresq.catalogue.dto.ServiceStatusRequestDto;
import com.roadresq.catalogue.dto.ServiceTypeRequestDto;
import com.roadresq.catalogue.service.ServiceTypeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/services")
@RequiredArgsConstructor
public class ServiceTypeController {

    private final ServiceTypeService serviceTypeService;

    // ---------- Admin ----------

    @PostMapping("/addService")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Object>> createServiceType(@Valid @RequestBody ServiceTypeRequestDto dto) {
        log.info("ServiceTypeController : Inside createServiceType()");
        return new ResponseEntity<>(serviceTypeService.createServiceType(dto), HttpStatus.CREATED);
    }

    @PutMapping("/updateService")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Object>> updateServiceType(@Valid @RequestBody ServiceTypeRequestDto dto) {
        log.info("ServiceTypeController : Inside updateServiceType()");
        return new ResponseEntity<>(serviceTypeService.updateServiceType(dto), HttpStatus.OK);
    }

    @PostMapping("/changeStatus")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Object>> changeServiceStatus(@Valid @RequestBody ServiceStatusRequestDto dto) {
        log.info("ServiceTypeController : Inside changeServiceStatus()");
        return new ResponseEntity<>(serviceTypeService.changeServiceStatus(dto), HttpStatus.OK);
    }

    @GetMapping("/getAllServices")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Object>> getAllServiceTypes() {
        log.info("ServiceTypeController : Inside getAllServiceTypes()");
        return new ResponseEntity<>(serviceTypeService.getAllServiceTypes(), HttpStatus.OK);
    }

    // ---------- Any logged-in user ----------

    @PostMapping("/getServices")
    public ResponseEntity<ApiResponse<Object>> getActiveServiceTypes(
            @RequestBody(required = false) ServiceFilterRequestDto dto) {
        log.info("ServiceTypeController : Inside getActiveServiceTypes()");
        return new ResponseEntity<>(serviceTypeService.getActiveServiceTypes(dto), HttpStatus.OK);
    }

    @PostMapping("/getService")
    public ResponseEntity<ApiResponse<Object>> getServiceTypeById(@Valid @RequestBody ServiceIdRequestDto dto) {
        log.info("ServiceTypeController : Inside getServiceTypeById()");
        return new ResponseEntity<>(serviceTypeService.getServiceTypeById(dto), HttpStatus.OK);
    }
}