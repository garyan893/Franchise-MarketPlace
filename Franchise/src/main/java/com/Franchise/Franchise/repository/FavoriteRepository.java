package com.Franchise.Franchise.repository;

import com.Franchise.Franchise.entity.Favorite;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FavoriteRepository extends JpaRepository<Favorite, Long> {
    Optional<Favorite> findByUserIdAndFranchiseId(Long userId, Long franchiseId);

    boolean existsByUserIdAndFranchiseId(Long userId, Long franchiseId);

    Page<Favorite> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);

    List<Favorite> findByUserId(Long userId);

    void deleteByUserIdAndFranchiseId(Long userId, Long franchiseId);
}
