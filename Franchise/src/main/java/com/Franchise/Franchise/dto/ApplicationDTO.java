package com.Franchise.Franchise.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApplicationDTO {
    private Long id;
    private String status;
    @NotBlank(message = "Application message is required")
    private String message;
    private String vendorComment;
    @DecimalMin(value = "0.0", message = "Proposed investment cannot be negative")
    private Double proposedInvestment;
    private FranchiseDTO franchise;
    private UserDTO applicant;
    private String appliedAt;
    private String updatedAt;
    private String approvedAt;
    private String rejectedAt;
}
