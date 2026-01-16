package com.tcs.nexus360.trustscore.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Response from AI Engine
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AIEngineResponse {
    private BigDecimal financialHealth;
    private BigDecimal onlineReputation;
    private BigDecimal complianceScore;
    private BigDecimal relationshipRisk;
    private BigDecimal geoActivity;
    private BigDecimal stabilityIndex;
}
