package com.Franchise.Franchise.repository;

import com.Franchise.Franchise.entity.Franchise;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FranchiseRepository extends JpaRepository<Franchise, Long>, JpaSpecificationExecutor<Franchise> {
    
    List<Franchise> findByVendorId(Long vendorId);
    
    Page<Franchise> findByIsActiveTrue(Pageable pageable);
    
    @Query("SELECT f FROM Franchise f WHERE f.isActive = true AND " +
           "(:keyword IS NULL OR LOWER(f.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(f.description) LIKE LOWER(CONCAT('%', :keyword, '%'))) AND " +
           "(:category IS NULL OR LOWER(f.category) = LOWER(:category)) AND " +
           "(:city IS NULL OR LOWER(f.city) = LOWER(:city)) AND " +
           "(:state IS NULL OR LOWER(f.state) = LOWER(:state)) AND " +
           "(:minInvestment IS NULL OR f.investmentMax >= :minInvestment) AND " +
           "(:maxInvestment IS NULL OR f.investmentMin <= :maxInvestment)")
    Page<Franchise> searchFranchises(
            @Param("keyword") String keyword,
            @Param("category") String category,
            @Param("city") String city,
            @Param("state") String state,
            @Param("minInvestment") Double minInvestment,
            @Param("maxInvestment") Double maxInvestment,
            Pageable pageable);
    
    Page<Franchise> findByCategory(String category, Pageable pageable);
    
    Page<Franchise> findByCity(String city, Pageable pageable);
    
    Page<Franchise> findByState(String state, Pageable pageable);

    Page<Franchise> findByVendorId(Long id, Pageable pageable);
}
