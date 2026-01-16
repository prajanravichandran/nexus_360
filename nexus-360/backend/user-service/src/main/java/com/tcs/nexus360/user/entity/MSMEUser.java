package com.tcs.nexus360.user.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * MSME User Entity
 */
@Entity
@Table(name = "msme_user")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MSMEUser {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String companyName;

    @Column(nullable = false)
    private String ownerName;

    @Column(nullable = false, unique = true)
    private String aadhaarEncrypted; // AES-256 encrypted

    @Column(nullable = false, unique = true)
    private String pan;

    @Column(unique = true)
    private String gstin;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String phone;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private UserRole role = UserRole.MSME;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private UserStatus status = UserStatus.PENDING;

    @Column(nullable = false)
    private String password; // BCrypt hashed

    @Column(nullable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public enum UserRole {
        MSME, BANK, ADMIN
    }

    public enum UserStatus {
        PENDING, VERIFIED, REJECTED, SUSPENDED
    }
}
