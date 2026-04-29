package com.Franchise.Franchise.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

@Entity
@Table(name = "franchises")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Franchise {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false)
    private String category; // food, tea, retail, etc.

    @Column(nullable = false)
    private Double investmentMin;

    @Column(nullable = false)
    private Double investmentMax;

    private Double expectedROI; // Expected Return on Investment %

    @Column(nullable = false)
    private String city;

    @Column(nullable = false)
    private String state;

    @Column(nullable = false)
    private String country;

    @Column(columnDefinition = "TEXT")
    private String supportProvided;

    @Column(columnDefinition = "TEXT")
    private String requirements;

    private String imageUrl;

    @Column(columnDefinition = "boolean default true")
    private Boolean isActive = true;

    private Double rating;

    private Integer totalApplications = 0;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vendor_id", nullable = false)
    private User vendor;

    @OneToMany(mappedBy = "franchise", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<FranchiseImage> images = new ArrayList<>();

    @OneToMany(mappedBy = "franchise", cascade = CascadeType.ALL)
    private Set<Application> applications = new HashSet<>();

    @Override
    public String toString() {
        return "Franchise{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", category='" + category + '\'' +
                ", investmentMin=" + investmentMin +
                ", investmentMax=" + investmentMax +
                ", location='" + city + ", " + state + ", " + country + '\'' +
                '}';
    }
}
