package com.Franchise.Franchise.controller;

import com.Franchise.Franchise.dto.ApiResponseDTO;
import com.Franchise.Franchise.entity.FieldOption;
import com.Franchise.Franchise.service.FieldOptionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin")
@CrossOrigin(origins = "*")
@Slf4j
public class AdminController {

    @Autowired
    private FieldOptionService fieldOptionService;

    @PostMapping("/fields/city")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<ApiResponseDTO<FieldOption>> addCity(
            @RequestBody Map<String, String> request) {
        log.info("Adding city: {}", request.get("value"));
        fieldOptionService.validateFieldType("city");
        FieldOption option = fieldOptionService.addFieldOption("city", request.get("value"));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponseDTO.success("City added successfully", option));
    }

    @PostMapping("/fields/state")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<ApiResponseDTO<FieldOption>> addState(
            @RequestBody Map<String, String> request) {
        log.info("Adding state: {}", request.get("value"));
        fieldOptionService.validateFieldType("state");
        FieldOption option = fieldOptionService.addFieldOption("state", request.get("value"));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponseDTO.success("State added successfully", option));
    }

    @PostMapping("/fields/category")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<ApiResponseDTO<FieldOption>> addCategory(
            @RequestBody Map<String, String> request) {
        log.info("Adding category: {}", request.get("value"));
        fieldOptionService.validateFieldType("category");
        FieldOption option = fieldOptionService.addFieldOption("category", request.get("value"));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponseDTO.success("Category added successfully", option));
    }

    @GetMapping("/fields/{fieldType}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<ApiResponseDTO<List<FieldOption>>> getFieldOptions(
            @PathVariable String fieldType) {
        log.info("Fetching field options for type: {}", fieldType);
        fieldOptionService.validateFieldType(fieldType);
        List<FieldOption> options = fieldOptionService.getFieldOptions(fieldType);
        return ResponseEntity.ok()
                .body(ApiResponseDTO.success("Field options fetched successfully", options));
    }

    @DeleteMapping("/fields/{id}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<ApiResponseDTO<?>> deleteFieldOption(@PathVariable Long id) {
        log.info("Deleting field option with id: {}", id);
        fieldOptionService.deleteFieldOption(id);
        return ResponseEntity.ok()
                .body(ApiResponseDTO.success("Field option deleted successfully", null));
    }
}
