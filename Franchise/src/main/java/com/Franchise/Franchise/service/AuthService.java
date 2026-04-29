package com.Franchise.Franchise.service;

import com.Franchise.Franchise.dto.LoginRequestDTO;
import com.Franchise.Franchise.dto.LoginResponseDTO;
import com.Franchise.Franchise.dto.RegisterRequestDTO;
import com.Franchise.Franchise.dto.UserDTO;
import com.Franchise.Franchise.entity.User;
import com.Franchise.Franchise.entity.UserRole;
import com.Franchise.Franchise.exception.DuplicateEmailException;
import com.Franchise.Franchise.exception.ResourceNotFoundException;
import com.Franchise.Franchise.repository.UserRepository;
import com.Franchise.Franchise.util.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private ModelMapper modelMapper;

    public UserDTO register(RegisterRequestDTO registerRequest) {
        log.info("Registering user: {}", registerRequest.getEmail());

        // Check if email already exists
        if (userRepository.existsByEmail(registerRequest.getEmail())) {
            throw new DuplicateEmailException("Email already registered: " + registerRequest.getEmail());
        }

        // Create new user
        User user = User.builder()
                .email(registerRequest.getEmail())
                .password(passwordEncoder.encode(registerRequest.getPassword()))
                .name(registerRequest.getName())
                .role(UserRole.valueOf(registerRequest.getRole()))
                .phone(registerRequest.getPhone())
                .city(registerRequest.getCity())
                .state(registerRequest.getState())
                .country(registerRequest.getCountry())
                .bio(registerRequest.getBio())
                .isActive(true)
                .build();

        User savedUser = userRepository.save(user);
        log.info("User registered successfully: {}", savedUser.getEmail());

        return modelMapper.map(savedUser, UserDTO.class);
    }

    public LoginResponseDTO login(LoginRequestDTO loginRequest) {
        log.info("User login attempt: {}", loginRequest.getEmail());

        try {
            // Authenticate user
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getEmail(),
                            loginRequest.getPassword()
                    )
            );

            // Get user details
            User user = userRepository.findByEmail(loginRequest.getEmail())
                    .orElseThrow(() -> new ResourceNotFoundException("User not found"));

            // Generate JWT token
            String token = jwtUtil.generateToken(user.getEmail(), user.getRole().toString());

            log.info("User logged in successfully: {}", user.getEmail());

            return LoginResponseDTO.builder()
                    .token(token)
                    .userId(user.getId())
                    .email(user.getEmail())
                    .name(user.getName())
                    .role(user.getRole().toString())
                    .expiresIn(String.valueOf(jwtUtil.getExpirationTime() / 1000))
                    .build();

        } catch (Exception e) {
            log.error("Login failed for user: {}", loginRequest.getEmail());
            throw new ResourceNotFoundException("Invalid email or password");
        }
    }

    public UserDTO getUserProfile(String email) {
        log.info("Fetching user profile: {}", email);
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
        return modelMapper.map(user, UserDTO.class);
    }

    public UserDTO updateUserProfile(String email, UserDTO userDTO) {
        log.info("Updating user profile: {}", email);
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));

        if (userDTO.getName() != null) user.setName(userDTO.getName());
        if (userDTO.getPhone() != null) user.setPhone(userDTO.getPhone());
        if (userDTO.getCity() != null) user.setCity(userDTO.getCity());
        if (userDTO.getState() != null) user.setState(userDTO.getState());
        if (userDTO.getCountry() != null) user.setCountry(userDTO.getCountry());
        if (userDTO.getBio() != null) user.setBio(userDTO.getBio());

        User updatedUser = userRepository.save(user);
        log.info("User profile updated: {}", email);

        return modelMapper.map(updatedUser, UserDTO.class);
    }
}
