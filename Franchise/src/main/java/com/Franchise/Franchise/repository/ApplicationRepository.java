package com.Franchise.Franchise.repository;

import com.Franchise.Franchise.entity.Application;
import com.Franchise.Franchise.entity.ApplicationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ApplicationRepository extends JpaRepository<Application, Long> {
    
    Page<Application> findByApplicantId(Long applicantId, Pageable pageable);
    
    @Query("SELECT a FROM Application a WHERE a.franchise.vendor.id = :vendorId")
    Page<Application> findByVendorId(@Param("vendorId") Long vendorId, Pageable pageable);
    
    Page<Application> findByFranchiseId(Long franchiseId, Pageable pageable);
    
    Page<Application> findByStatus(ApplicationStatus status, Pageable pageable);
    
    List<Application> findByFranchiseIdAndStatus(Long franchiseId, ApplicationStatus status);
    
    Optional<Application> findByApplicantIdAndFranchiseId(Long applicantId, Long franchiseId);
    
    @Query("SELECT COUNT(a) FROM Application a WHERE a.franchise.id = :franchiseId AND a.status = :status")
    Long countByFranchiseIdAndStatus(@Param("franchiseId") Long franchiseId, @Param("status") ApplicationStatus status);
}
