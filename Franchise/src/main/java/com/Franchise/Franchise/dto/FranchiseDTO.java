package com.Franchise.Franchise.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FranchiseDTO {
    private Long id;
    @NotBlank(message = "Title is required")
    private String title;
    private String description;
    @NotBlank(message = "Category is required")
    private String category;
    @NotNull(message = "Minimum investment is required")
    @DecimalMin(value = "0.0", message = "Minimum investment cannot be negative")
    private Double investmentMin;
    @NotNull(message = "Maximum investment is required")
    @DecimalMin(value = "0.0", message = "Maximum investment cannot be negative")
    private Double investmentMax;
    private Double expectedROI;
    @NotBlank(message = "City is required")
    private String city;
    @NotBlank(message = "State is required")
    private String state;
    @NotBlank(message = "Country is required")
    private String country;
    private String supportProvided;
    private String requirements;
    private String imageUrl;
    private Boolean isActive;
    private Double rating;
    private Double averageRating;
    private Long reviewCount;
    private Integer totalApplications;
    private UserDTO vendor;
    private List<FranchiseImageDTO> images;
    private String createdAt;
    private String updatedAt;
}
