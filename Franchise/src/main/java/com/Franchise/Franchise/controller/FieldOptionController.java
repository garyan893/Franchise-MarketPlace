package com.Franchise.Franchise.controller;

import com.Franchise.Franchise.dto.ApiResponseDTO;
import com.Franchise.Franchise.entity.FieldOption;
import com.Franchise.Franchise.service.FieldOptionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/fields")
@CrossOrigin(origins = "*")
@Slf4j
public class FieldOptionController {

    @Autowired
    private FieldOptionService fieldOptionService;

    @GetMapping("/{fieldType}")
    public ResponseEntity<ApiResponseDTO<List<FieldOption>>> getPublicFieldOptions(
            @PathVariable String fieldType) {
        log.info("Fetching public field options for type: {}", fieldType);
        fieldOptionService.validateFieldType(fieldType);
        List<FieldOption> options = fieldOptionService.getFieldOptions(fieldType);
        return ResponseEntity.ok()
                .body(ApiResponseDTO.success("Field options fetched successfully", options));
    }
}
