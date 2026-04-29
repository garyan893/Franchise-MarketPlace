package com.Franchise.Franchise.controller;

import com.Franchise.Franchise.dto.ApiResponseDTO;
import com.Franchise.Franchise.dto.FavoriteDTO;
import com.Franchise.Franchise.service.FavoriteService;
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
@RequestMapping("/api/v1/favorites")
@CrossOrigin(origins = "*")
@Slf4j
public class FavoriteController {

    @Autowired
    private FavoriteService favoriteService;

    @PostMapping("/{franchiseId}")
    @PreAuthorize("hasAuthority('ROLE_USER')")
    public ResponseEntity<ApiResponseDTO<FavoriteDTO>> addFavorite(
            @PathVariable Long franchiseId,
            Authentication authentication) {
        FavoriteDTO favorite = favoriteService.addFavorite(franchiseId, authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponseDTO.success("Franchise saved successfully", favorite));
    }

    @DeleteMapping("/{franchiseId}")
    @PreAuthorize("hasAuthority('ROLE_USER')")
    public ResponseEntity<ApiResponseDTO<?>> removeFavorite(
            @PathVariable Long franchiseId,
            Authentication authentication) {
        favoriteService.removeFavorite(franchiseId, authentication.getName());
        return ResponseEntity.ok(ApiResponseDTO.success("Franchise removed from favorites", null));
    }

    @GetMapping
    @PreAuthorize("hasAuthority('ROLE_USER')")
    public ResponseEntity<ApiResponseDTO<Page<FavoriteDTO>>> getFavorites(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            Authentication authentication) {
        Pageable pageable = PageRequest.of(page, size);
        Page<FavoriteDTO> favorites = favoriteService.getFavorites(authentication.getName(), pageable);
        return ResponseEntity.ok(ApiResponseDTO.success("Favorites fetched successfully", favorites));
    }
}
