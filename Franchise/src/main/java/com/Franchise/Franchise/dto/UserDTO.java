package com.Franchise.Franchise.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserDTO {
    private Long id;
    private String email;
    private String name;
    private String role;
    private String phone;
    private String city;
    private String state;
    private String country;
    private String bio;
    private Boolean isActive;
    private String createdAt;
}
