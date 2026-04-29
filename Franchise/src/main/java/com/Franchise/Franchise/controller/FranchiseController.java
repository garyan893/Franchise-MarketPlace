package com.Franchise.Franchise.controller;

import com.Franchise.Franchise.dto.ApiResponseDTO;
import com.Franchise.Franchise.dto.FranchiseDTO;
import com.Franchise.Franchise.dto.FranchiseImageDTO;
import com.Franchise.Franchise.dto.ImageUploadResponseDTO;
import com.Franchise.Franchise.service.FileStorageService;
import com.Franchise.Franchise.service.FranchiseService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/franchises")
@CrossOrigin(origins = "*")
@Slf4j
public class FranchiseController {

    @Autowired
    private FranchiseService franchiseService;

    @Autowired
    private FileStorageService fileStorageService;

    // Vendor endpoints
    @PostMapping
    @PreAuthorize("hasAuthority('ROLE_VENDOR')")
    public ResponseEntity<ApiResponseDTO<FranchiseDTO>> createFranchise(
            @Valid @RequestBody FranchiseDTO franchiseDTO,
            Authentication authentication) {
        log.info("Create franchise request from: {}", authentication.getName());
        FranchiseDTO createdFranchise = franchiseService.createFranchise(franchiseDTO, authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponseDTO.success("Franchise created successfully", createdFranchise));
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAuthority('ROLE_VENDOR')")
    public ResponseEntity<ApiResponseDTO<FranchiseDTO>> createFranchiseWithImage(
            @Valid @RequestPart("franchise") FranchiseDTO franchiseDTO,
            @RequestPart("image") MultipartFile image,
            Authentication authentication) {
        log.info("Create franchise with image request from: {}", authentication.getName());
        ImageUploadResponseDTO uploadResponse = fileStorageService.storeImage(image);
        franchiseDTO.setImageUrl(uploadResponse.getImageUrl());
        FranchiseDTO createdFranchise = franchiseService.createFranchise(franchiseDTO, authentication.getName());
        FranchiseImageDTO imageDTO = FranchiseImageDTO.builder()
                .imageUrl(uploadResponse.getImageUrl())
                .isPrimary(true)
                .build();
        franchiseService.addFranchiseImage(createdFranchise.getId(), imageDTO, authentication.getName());
        FranchiseDTO franchiseWithImages = franchiseService.getFranchiseById(createdFranchise.getId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponseDTO.success("Franchise created successfully", franchiseWithImages));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_VENDOR')")
    public ResponseEntity<ApiResponseDTO<FranchiseDTO>> updateFranchise(
            @PathVariable Long id,
            @RequestBody FranchiseDTO franchiseDTO,
            Authentication authentication) {
        log.info("Update franchise request for id: {}", id);
        FranchiseDTO updatedFranchise = franchiseService.updateFranchise(id, franchiseDTO, authentication.getName());
        return ResponseEntity.ok()
                .body(ApiResponseDTO.success("Franchise updated successfully", updatedFranchise));
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAuthority('ROLE_VENDOR')")
    public ResponseEntity<ApiResponseDTO<FranchiseDTO>> updateFranchiseWithImage(
            @PathVariable Long id,
            @RequestPart("franchise") FranchiseDTO franchiseDTO,
            @RequestPart(value = "image", required = false) MultipartFile image,
            Authentication authentication) {
        log.info("Update franchise with optional image request for id: {}", id);
        if (image != null && !image.isEmpty()) {
            ImageUploadResponseDTO uploadResponse = fileStorageService.storeImage(image);
            franchiseDTO.setImageUrl(uploadResponse.getImageUrl());
            FranchiseImageDTO imageDTO = FranchiseImageDTO.builder()
                    .imageUrl(uploadResponse.getImageUrl())
                    .isPrimary(false)
                    .build();
            franchiseService.addFranchiseImage(id, imageDTO, authentication.getName());
        }
        FranchiseDTO updatedFranchise = franchiseService.updateFranchise(id, franchiseDTO, authentication.getName());
        return ResponseEntity.ok()
                .body(ApiResponseDTO.success("Franchise updated successfully", updatedFranchise));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_VENDOR')")
    public ResponseEntity<ApiResponseDTO<?>> deleteFranchise(
            @PathVariable Long id,
            Authentication authentication) {
        log.info("Delete franchise request for id: {}", id);
        franchiseService.deleteFranchise(id, authentication.getName());
        return ResponseEntity.ok()
                .body(ApiResponseDTO.success("Franchise deleted successfully", null));
    }

    @PostMapping("/{id}/images")
    @PreAuthorize("hasAuthority('ROLE_VENDOR')")
    public ResponseEntity<ApiResponseDTO<FranchiseImageDTO>> addFranchiseImage(
            @PathVariable Long id,
            @RequestParam(value = "image", required = false) MultipartFile image,
            @RequestParam(value = "file", required = false) MultipartFile legacyFile,
            Authentication authentication) {
        log.info("Add image to franchise: {}", id);
        MultipartFile upload = image != null ? image : legacyFile;
        ImageUploadResponseDTO uploadResponse = fileStorageService.storeImage(upload);
        FranchiseImageDTO imageDTO = FranchiseImageDTO.builder()
                .imageUrl(uploadResponse.getImageUrl())
                .isPrimary(false)
                .build();

        franchiseService.addFranchiseImage(id, imageDTO, authentication.getName());

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponseDTO.success("Image added successfully", imageDTO));
    }

    @PostMapping("/upload-image")
    @PreAuthorize("hasAuthority('ROLE_VENDOR')")
    public ResponseEntity<ApiResponseDTO<ImageUploadResponseDTO>> uploadImage(
            @RequestParam("image") MultipartFile image) {
        log.info("Standalone franchise image upload request");
        ImageUploadResponseDTO uploadResponse = fileStorageService.storeImage(image);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponseDTO.success("Image uploaded successfully", uploadResponse));
    }

    @GetMapping("/vendor/my-franchises")
    @PreAuthorize("hasAuthority('ROLE_VENDOR')")
    public ResponseEntity<ApiResponseDTO<Page<FranchiseDTO>>> getVendorFranchises(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Authentication authentication) {
        log.info("Get vendor franchises request from: {}", authentication.getName());
        Pageable pageable = PageRequest.of(page, size);
        Page<FranchiseDTO> franchises = franchiseService.getFranchisesByVendor(authentication.getName(), pageable);
        return ResponseEntity.ok()
                .body(ApiResponseDTO.success("Franchises fetched successfully", franchises));
    }

    // Public endpoints
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponseDTO<FranchiseDTO>> getFranchiseById(@PathVariable Long id) {
        log.info("Get franchise by id: {}", id);
        FranchiseDTO franchise = franchiseService.getFranchiseById(id);
        return ResponseEntity.ok()
                .body(ApiResponseDTO.success("Franchise fetched successfully", franchise));
    }

    @GetMapping
    public ResponseEntity<ApiResponseDTO<Page<FranchiseDTO>>> getAllFranchises(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        log.info("Get all franchises request");
        Pageable pageable = PageRequest.of(page, size);
        Page<FranchiseDTO> franchises = franchiseService.getAllActiveFranchises(pageable);
        return ResponseEntity.ok()
                .body(ApiResponseDTO.success("Franchises fetched successfully", franchises));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponseDTO<Page<FranchiseDTO>>> searchFranchises(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String state,
            @RequestParam(required = false) Double minInvestment,
            @RequestParam(required = false) Double maxInvestment,
            @RequestParam(required = false) String sort,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        String searchKeyword = keyword != null ? keyword : name;
        log.info("Search franchises - keyword: {}, category: {}, city: {}, state: {}",
                searchKeyword, category, city, state);
        Pageable pageable = PageRequest.of(page, size, resolveSort(sort));
        Page<FranchiseDTO> franchises = franchiseService.searchFranchises(
                searchKeyword, category, city, state, minInvestment, maxInvestment, pageable
        );
        return ResponseEntity.ok()
                .body(ApiResponseDTO.success("Search completed successfully", franchises));
    }

    private Sort resolveSort(String sort) {
        if ("investment_asc".equalsIgnoreCase(sort)) {
            return Sort.by(Sort.Direction.ASC, "investmentMin");
        }
        if ("roi_desc".equalsIgnoreCase(sort)) {
            return Sort.by(Sort.Direction.DESC, "expectedROI");
        }
        return Sort.by(Sort.Direction.DESC, "createdAt");
    }
}
