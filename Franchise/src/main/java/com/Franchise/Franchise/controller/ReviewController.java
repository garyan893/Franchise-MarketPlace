package com.Franchise.Franchise.controller;

import com.Franchise.Franchise.dto.ApiResponseDTO;
import com.Franchise.Franchise.dto.ReviewDTO;
import com.Franchise.Franchise.service.ReviewService;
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
@RequestMapping("/api/v1/reviews")
@CrossOrigin(origins = "*")
@Slf4j
public class ReviewController {

    @Autowired
    private ReviewService reviewService;

    @PostMapping
    @PreAuthorize("hasAuthority('ROLE_USER')")
    public ResponseEntity<ApiResponseDTO<ReviewDTO>> createReview(
            @Valid @RequestBody ReviewDTO reviewDTO,
            Authentication authentication) {
        ReviewDTO review = reviewService.createReview(reviewDTO, authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponseDTO.success("Review added successfully", review));
    }

    @GetMapping("/{franchiseId}")
    public ResponseEntity<ApiResponseDTO<Page<ReviewDTO>>> getReviews(
            @PathVariable Long franchiseId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<ReviewDTO> reviews = reviewService.getReviews(franchiseId, pageable);
        return ResponseEntity.ok(ApiResponseDTO.success("Reviews fetched successfully", reviews));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_USER')")
    public ResponseEntity<ApiResponseDTO<?>> deleteReview(
            @PathVariable Long id,
            Authentication authentication) {
        reviewService.deleteReview(id, authentication.getName());
        return ResponseEntity.ok(ApiResponseDTO.success("Review deleted successfully", null));
    }
}
