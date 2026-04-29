package com.Franchise.Franchise.service;

import com.Franchise.Franchise.dto.FavoriteDTO;
import com.Franchise.Franchise.dto.FranchiseDTO;
import com.Franchise.Franchise.entity.Favorite;
import com.Franchise.Franchise.entity.Franchise;
import com.Franchise.Franchise.entity.User;
import com.Franchise.Franchise.exception.ResourceNotFoundException;
import com.Franchise.Franchise.repository.FavoriteRepository;
import com.Franchise.Franchise.repository.FranchiseRepository;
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
public class FavoriteService {

    @Autowired
    private FavoriteRepository favoriteRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private FranchiseRepository franchiseRepository;

    @Autowired
    private ModelMapper modelMapper;

    @Transactional
    public FavoriteDTO addFavorite(Long franchiseId, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Franchise franchise = franchiseRepository.findById(franchiseId)
                .orElseThrow(() -> new ResourceNotFoundException("Franchise not found"));

        Favorite favorite = favoriteRepository.findByUserIdAndFranchiseId(user.getId(), franchiseId)
                .orElseGet(() -> favoriteRepository.save(Favorite.builder()
                        .user(user)
                        .franchise(franchise)
                        .build()));
        log.info("Favorite saved for user {} and franchise {}", userEmail, franchiseId);
        return convertToDTO(favorite);
    }

    @Transactional
    public void removeFavorite(Long franchiseId, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        favoriteRepository.deleteByUserIdAndFranchiseId(user.getId(), franchiseId);
        log.info("Favorite removed for user {} and franchise {}", userEmail, franchiseId);
    }

    public Page<FavoriteDTO> getFavorites(String userEmail, Pageable pageable) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return favoriteRepository.findByUserIdOrderByCreatedAtDesc(user.getId(), pageable)
                .map(this::convertToDTO);
    }

    private FavoriteDTO convertToDTO(Favorite favorite) {
        return FavoriteDTO.builder()
                .id(favorite.getId())
                .franchise(modelMapper.map(favorite.getFranchise(), FranchiseDTO.class))
                .createdAt(favorite.getCreatedAt() != null ? favorite.getCreatedAt().toString() : null)
                .build();
    }
}
