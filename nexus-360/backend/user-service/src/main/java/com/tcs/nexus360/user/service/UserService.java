package com.tcs.nexus360.user.service;

import com.tcs.nexus360.common.event.MSMEOnboardedEvent;
import com.tcs.nexus360.common.security.AESUtil;
import com.tcs.nexus360.common.security.JwtUtil;
import com.tcs.nexus360.user.dto.AuthResponse;
import com.tcs.nexus360.user.dto.LoginRequest;
import com.tcs.nexus360.user.dto.RegisterRequest;
import com.tcs.nexus360.user.entity.MSMEUser;
import com.tcs.nexus360.user.exception.UserAlreadyExistsException;
import com.tcs.nexus360.user.exception.UserNotFoundException;
import com.tcs.nexus360.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * User Service - Handles registration, authentication, and KYC
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AESUtil aesUtil;
    private final KafkaTemplate<String, MSMEOnboardedEvent> kafkaTemplate;

    private static final String MSME_ONBOARDED_TOPIC = "msme-onboarded";

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        log.info("Registering new MSME: {}", request.getCompanyName());

        // Check if user already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new UserAlreadyExistsException("Email already registered: " + request.getEmail());
        }
        if (userRepository.existsByPan(request.getPan())) {
            throw new UserAlreadyExistsException("PAN already registered: " + request.getPan());
        }
        if (userRepository.existsByGstin(request.getGstin())) {
            throw new UserAlreadyExistsException("GSTIN already registered: " + request.getGstin());
        }

        // Create new user
        MSMEUser user = new MSMEUser();
        user.setCompanyName(request.getCompanyName());
        user.setOwnerName(request.getOwnerName());
        user.setAadhaarEncrypted(aesUtil.encrypt(request.getAadhaar())); // Encrypt Aadhaar
        user.setPan(request.getPan().toUpperCase());
        user.setGstin(request.getGstin().toUpperCase());
        user.setEmail(request.getEmail().toLowerCase());
        user.setPhone(request.getPhone());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(MSMEUser.UserRole.MSME);
        user.setStatus(MSMEUser.UserStatus.PENDING);

        MSMEUser savedUser = userRepository.save(user);
        log.info("User registered successfully with ID: {}", savedUser.getId());

        // Publish Kafka event
        MSMEOnboardedEvent event = new MSMEOnboardedEvent(
                savedUser.getId(),
                savedUser.getCompanyName(),
                savedUser.getOwnerName(),
                savedUser.getPan(),
                savedUser.getGstin(),
                savedUser.getEmail(),
                LocalDateTime.now()
        );
        kafkaTemplate.send(MSME_ONBOARDED_TOPIC, event);
        log.info("Published MSME_ONBOARDED event for user ID: {}", savedUser.getId());

        // Generate JWT token
        String token = jwtUtil.generateToken(savedUser.getEmail(), savedUser.getRole().name());

        return new AuthResponse(
                token,
                savedUser.getEmail(),
                savedUser.getRole().name(),
                savedUser.getId(),
                "Registration successful. KYC verification pending."
        );
    }

    public AuthResponse login(LoginRequest request) {
        log.info("Login attempt for email: {}", request.getEmail());

        MSMEUser user = userRepository.findByEmail(request.getEmail().toLowerCase())
                .orElseThrow(() -> new UserNotFoundException("Invalid email or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new UserNotFoundException("Invalid email or password");
        }

        if (user.getStatus() == MSMEUser.UserStatus.SUSPENDED) {
            throw new RuntimeException("Account is suspended. Please contact support.");
        }

        String token = jwtUtil.generateToken(user.getEmail(), user.getRole().name());

        return new AuthResponse(
                token,
                user.getEmail(),
                user.getRole().name(),
                user.getId(),
                "Login successful"
        );
    }

    public MSMEUser getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found with ID: " + id));
    }

    public MSMEUser getUserByEmail(String email) {
        return userRepository.findByEmail(email.toLowerCase())
                .orElseThrow(() -> new UserNotFoundException("User not found with email: " + email));
    }
}
