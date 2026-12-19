package com.SentinelAI.sentinelai.service.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import com.SentinelAI.sentinelai.common.response.ApiResponse;
import com.SentinelAI.sentinelai.service.ServiceService;
import com.SentinelAI.sentinelai.service.dto.request.CreateServiceRequest;
import com.SentinelAI.sentinelai.service.dto.request.UpdateServiceRequest;
import com.SentinelAI.sentinelai.service.dto.response.ServiceResponse;

import java.util.List;

@RestController
@RequestMapping("/api/v1/projects/{projectId}/services")
public class ServiceController {

    private final ServiceService serviceService;

    public ServiceController(ServiceService serviceService) {
        this.serviceService = serviceService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ServiceResponse>> createService(
            @PathVariable Long projectId,
            @Valid @RequestBody CreateServiceRequest request,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        ServiceResponse response = serviceService.createService(
                projectId,
                userDetails.getUsername(),
                request
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(
                        "Service created successfully",
                        response
                ));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ServiceResponse>>> getAllServices(
            @PathVariable Long projectId,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        List<ServiceResponse> services = serviceService.getAllServices(
                projectId,
                userDetails.getUsername()
        );

        return ResponseEntity.ok(
                ApiResponse.success("Services fetched successfully", services)
        );
    }

    @GetMapping("/{serviceId}")
    public ResponseEntity<ApiResponse<ServiceResponse>> getServiceById(
            @PathVariable Long projectId,
            @PathVariable Long serviceId,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        ServiceResponse response = serviceService.getServiceById(
                projectId,
                serviceId,
                userDetails.getUsername()
        );

        return ResponseEntity.ok(
                ApiResponse.success("Service fetched successfully", response)
        );
    }

    @PutMapping("/{serviceId}")
    public ResponseEntity<ApiResponse<ServiceResponse>> updateService(
            @PathVariable Long projectId,
            @PathVariable Long serviceId,
            @Valid @RequestBody UpdateServiceRequest request,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        ServiceResponse response = serviceService.updateService(
                projectId,
                serviceId,
                userDetails.getUsername(),
                request
        );

        return ResponseEntity.ok(
                ApiResponse.success("Service updated successfully", response)
        );
    }

    @DeleteMapping("/{serviceId}")
    public ResponseEntity<Void> deleteService(
            @PathVariable Long projectId,
            @PathVariable Long serviceId,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        serviceService.deleteService(
                projectId,
                serviceId,
                userDetails.getUsername()
        );

        return ResponseEntity.noContent().build();
    }
}
