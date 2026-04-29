package com.Franchise.Franchise.controller;

import com.Franchise.Franchise.dto.ApiResponseDTO;
import com.Franchise.Franchise.dto.ApplicationDTO;
import com.Franchise.Franchise.dto.ApplicationStatusUpdateDTO;
import com.Franchise.Franchise.entity.ApplicationStatus;
import com.Franchise.Franchise.service.ApplicationService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/applications")
@CrossOrigin(origins = "*")
@Slf4j
public class ApplicationController {

    @Autowired
    private ApplicationService applicationService;

    @PostMapping
    @PreAuthorize("hasAuthority('ROLE_USER')")
    public ResponseEntity<ApiResponseDTO<ApplicationDTO>> createApplication(
            @Valid @RequestBody ApplicationDTO applicationDTO,
            Authentication authentication) {
        if (applicationDTO.getFranchise() == null || applicationDTO.getFranchise().getId() == null) {
            return ResponseEntity.badRequest()
                    .body(ApiResponseDTO.error("Franchise id is required"));
        }
        ApplicationDTO createdApplication = applicationService.applyForFranchise(
                applicationDTO.getFranchise().getId(), applicationDTO, authentication.getName()
        );
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponseDTO.success("Application submitted successfully", createdApplication));
    }

    @PostMapping("/franchise/{franchiseId}")
    @PreAuthorize("hasAuthority('ROLE_USER')")
    public ResponseEntity<ApiResponseDTO<ApplicationDTO>> applyForFranchise(
            @PathVariable Long franchiseId,
            @Valid @RequestBody ApplicationDTO applicationDTO,
            Authentication authentication) {
        log.info("Application submission from: {} for franchise: {}", authentication.getName(), franchiseId);
        ApplicationDTO createdApplication = applicationService.applyForFranchise(
                franchiseId, applicationDTO, authentication.getName()
        );
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponseDTO.success("Application submitted successfully", createdApplication));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponseDTO<ApplicationDTO>> getApplicationById(@PathVariable Long id) {
        log.info("Get application by id: {}", id);
        ApplicationDTO application = applicationService.getApplicationById(id);
        return ResponseEntity.ok()
                .body(ApiResponseDTO.success("Application fetched successfully", application));
    }

    @GetMapping("/my-applications")
    @PreAuthorize("hasAuthority('ROLE_USER')")
    public ResponseEntity<ApiResponseDTO<Page<ApplicationDTO>>> getMyApplications(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Authentication authentication) {
        log.info("Get my applications request from: {}", authentication.getName());
        Pageable pageable = PageRequest.of(page, size);
        Page<ApplicationDTO> applications = applicationService.getApplicationsByApplicant(
                authentication.getName(), pageable
        );
        return ResponseEntity.ok()
                .body(ApiResponseDTO.success("Applications fetched successfully", applications));
    }

    @GetMapping("/user")
    @PreAuthorize("hasAuthority('ROLE_USER')")
    public ResponseEntity<ApiResponseDTO<Page<ApplicationDTO>>> getUserApplications(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Authentication authentication) {
        Pageable pageable = PageRequest.of(page, size);
        Page<ApplicationDTO> applications = applicationService.getApplicationsByApplicant(
                authentication.getName(), pageable
        );
        return ResponseEntity.ok()
                .body(ApiResponseDTO.success("Applications fetched successfully", applications));
    }

    @GetMapping("/vendor/received")
    @PreAuthorize("hasAuthority('ROLE_VENDOR')")
    public ResponseEntity<ApiResponseDTO<Page<ApplicationDTO>>> getVendorApplications(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Authentication authentication) {
        log.info("Get vendor applications request from: {}", authentication.getName());
        Pageable pageable = PageRequest.of(page, size);
        Page<ApplicationDTO> applications = applicationService.getApplicationsByVendor(
                authentication.getName(), pageable
        );
        return ResponseEntity.ok()
                .body(ApiResponseDTO.success("Applications fetched successfully", applications));
    }

    @GetMapping("/vendor")
    @PreAuthorize("hasAuthority('ROLE_VENDOR')")
    public ResponseEntity<ApiResponseDTO<Page<ApplicationDTO>>> getVendorApplicationsV2(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Authentication authentication) {
        Pageable pageable = PageRequest.of(page, size);
        Page<ApplicationDTO> applications = applicationService.getApplicationsByVendor(
                authentication.getName(), pageable
        );
        return ResponseEntity.ok()
                .body(ApiResponseDTO.success("Applications fetched successfully", applications));
    }

    @GetMapping("/franchise/{franchiseId}")
    @PreAuthorize("hasAuthority('ROLE_VENDOR')")
    public ResponseEntity<ApiResponseDTO<Page<ApplicationDTO>>> getFranchiseApplications(
            @PathVariable Long franchiseId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        log.info("Get applications for franchise: {}", franchiseId);
        Pageable pageable = PageRequest.of(page, size);
        Page<ApplicationDTO> applications = applicationService.getApplicationsByFranchise(franchiseId, pageable);
        return ResponseEntity.ok()
                .body(ApiResponseDTO.success("Applications fetched successfully", applications));
    }

    @PostMapping("/{applicationId}/approve")
    @PreAuthorize("hasAuthority('ROLE_VENDOR')")
    public ResponseEntity<ApiResponseDTO<ApplicationDTO>> approveApplication(
            @PathVariable Long applicationId,
            Authentication authentication) {
        log.info("Approve application: {}", applicationId);
        ApplicationDTO approvedApplication = applicationService.approveApplication(
                applicationId, authentication.getName()
        );
        return ResponseEntity.ok()
                .body(ApiResponseDTO.success("Application approved successfully", approvedApplication));
    }

    @PutMapping("/{applicationId}/status")
    @PreAuthorize("hasAuthority('ROLE_VENDOR')")
    public ResponseEntity<ApiResponseDTO<ApplicationDTO>> updateStatus(
            @PathVariable Long applicationId,
            @Valid @RequestBody ApplicationStatusUpdateDTO statusUpdateDTO,
            Authentication authentication) {
        ApplicationStatus status = ApplicationStatus.valueOf(statusUpdateDTO.getStatus().toUpperCase());
        ApplicationDTO updatedApplication = applicationService.updateApplicationStatus(
                applicationId, status, statusUpdateDTO.getVendorComment(), authentication.getName()
        );
        return ResponseEntity.ok()
                .body(ApiResponseDTO.success("Application status updated successfully", updatedApplication));
    }

    @PostMapping("/{applicationId}/reject")
    @PreAuthorize("hasAuthority('ROLE_VENDOR')")
    public ResponseEntity<ApiResponseDTO<ApplicationDTO>> rejectApplication(
            @PathVariable Long applicationId,
            @RequestParam(required = false) String comment,
            Authentication authentication) {
        log.info("Reject application: {}", applicationId);
        ApplicationDTO rejectedApplication = applicationService.rejectApplication(
                applicationId, comment, authentication.getName()
        );
        return ResponseEntity.ok()
                .body(ApiResponseDTO.success("Application rejected successfully", rejectedApplication));
    }
}
