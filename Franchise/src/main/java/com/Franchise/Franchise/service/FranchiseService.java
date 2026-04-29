package com.Franchise.Franchise.service;

import com.Franchise.Franchise.dto.FranchiseDTO;
import com.Franchise.Franchise.dto.FranchiseImageDTO;
import com.Franchise.Franchise.entity.Franchise;
import com.Franchise.Franchise.entity.FranchiseImage;
import com.Franchise.Franchise.entity.User;
import com.Franchise.Franchise.exception.ResourceNotFoundException;
import com.Franchise.Franchise.repository.FranchiseImageRepository;
import com.Franchise.Franchise.repository.FranchiseRepository;
import com.Franchise.Franchise.repository.ReviewRepository;
import com.Franchise.Franchise.repository.UserRepository;
import jakarta.persistence.criteria.Predicate;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class FranchiseService {

    private static final int MAX_IMAGES_PER_FRANCHISE = 10;

    @Autowired
    private FranchiseRepository franchiseRepository;

    @Autowired
    private FranchiseImageRepository franchiseImageRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private ModelMapper modelMapper;

    public FranchiseDTO createFranchise(FranchiseDTO franchiseDTO, String vendorEmail) {
        log.info("Creating new franchise by vendor: {}", vendorEmail);

        User vendor = userRepository.findByEmail(vendorEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Vendor not found"));

        Franchise franchise = modelMapper.map(franchiseDTO, Franchise.class);
        franchise.setVendor(vendor);
        franchise.setTotalApplications(0);

        Franchise savedFranchise = franchiseRepository.save(franchise);
        log.info("Franchise created successfully: {}", savedFranchise.getId());

        return convertToDTO(savedFranchise);
    }

    public FranchiseDTO updateFranchise(Long franchiseId, FranchiseDTO franchiseDTO, String vendorEmail) {
        log.info("Updating franchise: {}", franchiseId);

        Franchise franchise = franchiseRepository.findById(franchiseId)
                .orElseThrow(() -> new ResourceNotFoundException("Franchise not found"));

        // Verify ownership
        if (!franchise.getVendor().getEmail().equals(vendorEmail)) {
            throw new ResourceNotFoundException("You are not authorized to update this franchise");
        }

        if (franchiseDTO.getTitle() != null) franchise.setTitle(franchiseDTO.getTitle());
        if (franchiseDTO.getDescription() != null) franchise.setDescription(franchiseDTO.getDescription());
        if (franchiseDTO.getCategory() != null) franchise.setCategory(franchiseDTO.getCategory());
        if (franchiseDTO.getInvestmentMin() != null) franchise.setInvestmentMin(franchiseDTO.getInvestmentMin());
        if (franchiseDTO.getInvestmentMax() != null) franchise.setInvestmentMax(franchiseDTO.getInvestmentMax());
        if (franchiseDTO.getExpectedROI() != null) franchise.setExpectedROI(franchiseDTO.getExpectedROI());
        if (franchiseDTO.getCity() != null) franchise.setCity(franchiseDTO.getCity());
        if (franchiseDTO.getState() != null) franchise.setState(franchiseDTO.getState());
        if (franchiseDTO.getCountry() != null) franchise.setCountry(franchiseDTO.getCountry());
        if (franchiseDTO.getSupportProvided() != null) franchise.setSupportProvided(franchiseDTO.getSupportProvided());
        if (franchiseDTO.getRequirements() != null) franchise.setRequirements(franchiseDTO.getRequirements());
        if (franchiseDTO.getImageUrl() != null) franchise.setImageUrl(franchiseDTO.getImageUrl());
        if (franchiseDTO.getIsActive() != null) franchise.setIsActive(franchiseDTO.getIsActive());

        Franchise updatedFranchise = franchiseRepository.save(franchise);
        log.info("Franchise updated: {}", franchiseId);

        return convertToDTO(updatedFranchise);
    }

    public void deleteFranchise(Long franchiseId, String vendorEmail) {
        log.info("Deleting franchise: {}", franchiseId);

        Franchise franchise = franchiseRepository.findById(franchiseId)
                .orElseThrow(() -> new ResourceNotFoundException("Franchise not found"));

        if (!franchise.getVendor().getEmail().equals(vendorEmail)) {
            throw new ResourceNotFoundException("You are not authorized to delete this franchise");
        }

        franchiseRepository.delete(franchise);
        log.info("Franchise deleted: {}", franchiseId);
    }

    public FranchiseDTO getFranchiseById(Long franchiseId) {
        log.info("Fetching franchise: {}", franchiseId);

        Franchise franchise = franchiseRepository.findById(franchiseId)
                .orElseThrow(() -> new ResourceNotFoundException("Franchise not found with id: " + franchiseId));

        return convertToDTO(franchise);
    }

    public Page<FranchiseDTO> getAllActiveFranchises(Pageable pageable) {
        log.info("Fetching all active franchises");

        Page<Franchise> franchisePage = franchiseRepository.findByIsActiveTrue(pageable);
        return franchisePage.map(this::convertToDTO);
    }

    public Page<FranchiseDTO> searchFranchises(String keyword, String category, String city, String state,
                                               Double minInvestment, Double maxInvestment, Pageable pageable) {
        log.info("Searching franchises with filters - keyword: {}, category: {}, city: {}, state: {}",
                keyword, category, city, state);

        Page<Franchise> franchisePage = franchiseRepository.findAll(
                buildSearchSpec(clean(keyword), clean(category), clean(city), clean(state), minInvestment, maxInvestment),
                pageable
        );

        return franchisePage.map(this::convertToDTO);
    }

    private Specification<Franchise> buildSearchSpec(String keyword, String category, String city, String state,
                                                     Double minInvestment, Double maxInvestment) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.isTrue(root.get("isActive")));

            if (keyword != null) {
                String pattern = "%" + keyword.toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("title")), pattern),
                        cb.like(cb.lower(root.get("description")), pattern)
                ));
            }
            if (category != null) {
                predicates.add(cb.equal(cb.lower(root.get("category")), category.toLowerCase()));
            }
            if (city != null) {
                predicates.add(cb.equal(cb.lower(root.get("city")), city.toLowerCase()));
            }
            if (state != null) {
                predicates.add(cb.equal(cb.lower(root.get("state")), state.toLowerCase()));
            }
            if (minInvestment != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("investmentMax"), minInvestment));
            }
            if (maxInvestment != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("investmentMin"), maxInvestment));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    private String clean(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        return value.trim();
    }

    public Page<FranchiseDTO> getFranchisesByVendor(String vendorEmail, Pageable pageable) {
        log.info("Fetching franchises for vendor: {}", vendorEmail);

        User vendor = userRepository.findByEmail(vendorEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Vendor not found"));

        Page<Franchise> franchisePage = franchiseRepository.findByVendorId(vendor.getId(), pageable);
        return franchisePage.map(this::convertToDTO);
    }

    public void addFranchiseImage(Long franchiseId, FranchiseImageDTO imageDTO) {
        log.info("Adding image to franchise: {}", franchiseId);

        Franchise franchise = franchiseRepository.findById(franchiseId)
                .orElseThrow(() -> new ResourceNotFoundException("Franchise not found"));

        long imageCount = franchiseImageRepository.countByFranchiseId(franchiseId);
        if (imageCount >= MAX_IMAGES_PER_FRANCHISE) {
            throw new IllegalArgumentException("A franchise can have up to 10 images");
        }

        FranchiseImage image = FranchiseImage.builder()
                .imageUrl(imageDTO.getImageUrl())
                .isPrimary(imageCount == 0 || Boolean.TRUE.equals(imageDTO.getIsPrimary()))
                .franchise(franchise)
                .build();

        franchiseImageRepository.save(image);
        if (imageCount == 0) {
            franchise.setImageUrl(imageDTO.getImageUrl());
            franchiseRepository.save(franchise);
        }
        log.info("Image added to franchise: {}", franchiseId);
    }

    public void addFranchiseImage(Long franchiseId, FranchiseImageDTO imageDTO, String vendorEmail) {
        Franchise franchise = franchiseRepository.findById(franchiseId)
                .orElseThrow(() -> new ResourceNotFoundException("Franchise not found"));

        if (!franchise.getVendor().getEmail().equals(vendorEmail)) {
            throw new ResourceNotFoundException("You are not authorized to update this franchise");
        }

        addFranchiseImage(franchiseId, imageDTO);
    }

    private FranchiseDTO convertToDTO(Franchise franchise) {
        FranchiseDTO dto = modelMapper.map(franchise, FranchiseDTO.class);
        dto.setAverageRating(reviewRepository.getAverageRating(franchise.getId()));
        dto.setReviewCount(reviewRepository.countByFranchiseId(franchise.getId()));

        // Map images
        if (franchise.getImages() != null && !franchise.getImages().isEmpty()) {
            dto.setImages(franchise.getImages().stream()
                    .map(img -> modelMapper.map(img, FranchiseImageDTO.class))
                    .collect(Collectors.toList()));
        }

        return dto;
    }
}
