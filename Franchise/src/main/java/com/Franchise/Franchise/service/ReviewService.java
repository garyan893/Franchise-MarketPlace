package com.Franchise.Franchise.service;

import com.Franchise.Franchise.dto.ReviewDTO;
import com.Franchise.Franchise.dto.UserDTO;
import com.Franchise.Franchise.entity.Franchise;
import com.Franchise.Franchise.entity.Review;
import com.Franchise.Franchise.entity.User;
import com.Franchise.Franchise.exception.DuplicateApplicationException;
import com.Franchise.Franchise.exception.ResourceNotFoundException;
import com.Franchise.Franchise.repository.FranchiseRepository;
import com.Franchise.Franchise.repository.ReviewRepository;
import com.Franchise.Franchise.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
public class ReviewService {

    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private FranchiseRepository franchiseRepository;

    @Autowired
    private ModelMapper modelMapper;

    @Transactional
    public ReviewDTO createReview(ReviewDTO reviewDTO, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Franchise franchise = franchiseRepository.findById(reviewDTO.getFranchiseId())
                .orElseThrow(() -> new ResourceNotFoundException("Franchise not found"));

        if (reviewRepository.existsByUserIdAndFranchiseId(user.getId(), franchise.getId())) {
            throw new DuplicateApplicationException("You have already reviewed this franchise");
        }

        Review review = Review.builder()
                .user(user)
                .franchise(franchise)
                .rating(reviewDTO.getRating())
                .comment(reviewDTO.getComment())
                .build();
        Review savedReview = reviewRepository.save(review);
        updateFranchiseRating(franchise);
        log.info("Review created by {} for franchise {}", userEmail, franchise.getId());
        return convertToDTO(savedReview);
    }

    public Page<ReviewDTO> getReviews(Long franchiseId, Pageable pageable) {
        return reviewRepository.findByFranchiseIdOrderByCreatedAtDesc(franchiseId, pageable)
                .map(this::convertToDTO);
    }

    @Transactional
    public void deleteReview(Long reviewId, String userEmail) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found"));
        if (!review.getUser().getEmail().equals(userEmail)) {
            throw new ResourceNotFoundException("Review not found");
        }
        Franchise franchise = review.getFranchise();
        reviewRepository.delete(review);
        updateFranchiseRating(franchise);
        log.info("Review deleted: {}", reviewId);
    }

    private void updateFranchiseRating(Franchise franchise) {
        franchise.setRating(reviewRepository.getAverageRating(franchise.getId()));
        franchiseRepository.save(franchise);
    }

    private ReviewDTO convertToDTO(Review review) {
        return ReviewDTO.builder()
                .id(review.getId())
                .franchiseId(review.getFranchise().getId())
                .rating(review.getRating())
                .comment(review.getComment())
                .user(modelMapper.map(review.getUser(), UserDTO.class))
                .createdAt(review.getCreatedAt() != null ? review.getCreatedAt().toString() : null)
                .build();
    }
}
