package com.Franchise.Franchise.repository;

import com.Franchise.Franchise.entity.Review;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {
    Page<Review> findByFranchiseIdOrderByCreatedAtDesc(Long franchiseId, Pageable pageable);

    Optional<Review> findByUserIdAndFranchiseId(Long userId, Long franchiseId);

    boolean existsByUserIdAndFranchiseId(Long userId, Long franchiseId);

    Long countByFranchiseId(Long franchiseId);

    @Query("SELECT COALESCE(AVG(r.rating), 0) FROM Review r WHERE r.franchise.id = :franchiseId")
    Double getAverageRating(@Param("franchiseId") Long franchiseId);
}
