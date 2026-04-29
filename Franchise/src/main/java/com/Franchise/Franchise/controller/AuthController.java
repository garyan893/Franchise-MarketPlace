package com.Franchise.Franchise.controller;

import com.Franchise.Franchise.dto.ApiResponseDTO;
import com.Franchise.Franchise.dto.LoginRequestDTO;
import com.Franchise.Franchise.dto.RegisterRequestDTO;
import com.Franchise.Franchise.dto.UserDTO;
import com.Franchise.Franchise.service.AuthService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@CrossOrigin(origins = "*")
@Slf4j
public class AuthController {

    @Autowired
    private AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<ApiResponseDTO<UserDTO>> register(@Valid @RequestBody RegisterRequestDTO registerRequest) {
        log.info("Register request received for email: {}", registerRequest.getEmail());
        UserDTO userDTO = authService.register(registerRequest);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponseDTO.success("User registered successfully", userDTO));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponseDTO<?>> login(@Valid @RequestBody LoginRequestDTO loginRequest) {
        log.info("Login request received for email: {}", loginRequest.getEmail());
        return ResponseEntity.ok()
                .body(ApiResponseDTO.success("Login successful", authService.login(loginRequest)));
    }

    @GetMapping("/profile")
    public ResponseEntity<ApiResponseDTO<UserDTO>> getProfile(Authentication authentication) {
        log.info("Profile request received for user: {}", authentication.getName());
        UserDTO userDTO = authService.getUserProfile(authentication.getName());
        return ResponseEntity.ok()
                .body(ApiResponseDTO.success("Profile fetched successfully", userDTO));
    }

    @PutMapping("/profile")
    public ResponseEntity<ApiResponseDTO<UserDTO>> updateProfile(
            @RequestBody UserDTO userDTO,
            Authentication authentication) {
        log.info("Profile update request received for user: {}", authentication.getName());
        UserDTO updatedUser = authService.updateUserProfile(authentication.getName(), userDTO);
        return ResponseEntity.ok()
                .body(ApiResponseDTO.success("Profile updated successfully", updatedUser));
    }
}
