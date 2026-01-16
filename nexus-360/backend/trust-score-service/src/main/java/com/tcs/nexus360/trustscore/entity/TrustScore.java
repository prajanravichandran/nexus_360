package com.tcs.nexus360.trustscore.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Trust Score Entity
 */
@Entity
@Table(name = "trust_score")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TrustScore {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private Long msmeId;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal financialHealth;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal onlineReputation;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal complianceScore;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal relationshipRisk;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal geoActivity;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal stabilityIndex;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal finalScore;

    @Column(nullable = false)
    private LocalDateTime calculatedAt;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private ScoreStatus status = ScoreStatus.PENDING;

    @PrePersist
    protected void onCreate() {
        calculatedAt = LocalDateTime.now();
    }

    public enum ScoreStatus {
        PENDING, CALCULATED, FAILED
    }
}
