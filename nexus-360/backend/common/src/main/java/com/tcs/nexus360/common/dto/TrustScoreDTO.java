package com.tcs.nexus360.common.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO for Trust Score response
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TrustScoreDTO {
    private Long id;
    private Long msmeId;
    private BigDecimal financialHealth;
    private BigDecimal onlineReputation;
    private BigDecimal complianceScore;
    private BigDecimal relationshipRisk;
    private BigDecimal geoActivity;
    private BigDecimal stabilityIndex;
    private BigDecimal finalScore;
    private LocalDateTime calculatedAt;
    private String status;
}
