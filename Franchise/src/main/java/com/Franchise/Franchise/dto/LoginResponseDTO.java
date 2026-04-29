package com.Franchise.Franchise.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoginResponseDTO {
    private String token;
    private String refreshToken;
    private Long userId;
    private String email;
    private String name;
    private String role;
    private String expiresIn; // Token expiration time in seconds
}
