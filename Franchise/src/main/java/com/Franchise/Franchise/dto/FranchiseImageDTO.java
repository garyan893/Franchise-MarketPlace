package com.Franchise.Franchise.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FranchiseImageDTO {
    private Long id;
    private String imageUrl;
    private Boolean isPrimary;
}
