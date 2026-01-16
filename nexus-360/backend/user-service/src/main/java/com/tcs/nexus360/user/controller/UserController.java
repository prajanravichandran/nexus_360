package com.tcs.nexus360.user.controller;

import com.tcs.nexus360.user.dto.AuthResponse;
import com.tcs.nexus360.user.dto.LoginRequest;
import com.tcs.nexus360.user.dto.RegisterRequest;
import com.tcs.nexus360.user.entity.MSMEUser;
import com.tcs.nexus360.user.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * User Controller - REST APIs for user management
 */
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class UserController {

    private final UserService userService;

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        log.info("Received registration request for: {}", request.getCompanyName());
        AuthResponse response = userService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        log.info("Received login request for: {}", request.getEmail());
        AuthResponse response = userService.login(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<MSMEUser> getUserById(@PathVariable Long id) {
        MSMEUser user = userService.getUserById(id);
        // Don't expose encrypted Aadhaar in response
        user.setAadhaarEncrypted("***");
        return ResponseEntity.ok(user);
    }

    @GetMapping("/email/{email}")
    public ResponseEntity<MSMEUser> getUserByEmail(@PathVariable String email) {
        MSMEUser user = userService.getUserByEmail(email);
        user.setAadhaarEncrypted("***");
        return ResponseEntity.ok(user);
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("User Service is running");
    }
}
