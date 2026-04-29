package com.Franchise.Franchise.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import java.time.LocalDateTime;

@Entity
@Table(name = "field_options")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FieldOption {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String fieldType; // city, state, category

    @Column(nullable = false)
    private String value;

    @Column(nullable = false)
    private Integer displayOrder = 0;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    @Override
    public String toString() {
        return "FieldOption{" +
                "id=" + id +
                ", fieldType='" + fieldType + '\'' +
                ", value='" + value + '\'' +
                ", displayOrder=" + displayOrder +
                '}';
    }
}
