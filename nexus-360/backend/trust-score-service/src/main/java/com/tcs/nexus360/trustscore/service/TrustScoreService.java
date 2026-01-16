package com.tcs.nexus360.trustscore.service;

import com.tcs.nexus360.common.event.MSMEOnboardedEvent;
import com.tcs.nexus360.trustscore.dto.AIEngineResponse;
import com.tcs.nexus360.trustscore.entity.TrustScore;
import com.tcs.nexus360.trustscore.repository.TrustScoreRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.Map;

/**
 * Trust Score Service - Calculates final trust score using weighted formula
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class TrustScoreService {

    private final TrustScoreRepository trustScoreRepository;
    private final AIEngineClient aiEngineClient;
    private final KafkaTemplate<String, Map<String, Object>> kafkaTemplate;

    private static final String TRUST_SCORE_READY_TOPIC = "trust-score-ready";

    // Trust Score Formula Weights
    private static final BigDecimal WEIGHT_FINANCIAL_HEALTH = new BigDecimal("0.30");
    private static final BigDecimal WEIGHT_ONLINE_REPUTATION = new BigDecimal("0.20");
    private static final BigDecimal WEIGHT_COMPLIANCE = new BigDecimal("0.15");
    private static final BigDecimal WEIGHT_RELATIONSHIP_RISK = new BigDecimal("0.15");
    private static final BigDecimal WEIGHT_GEO_ACTIVITY = new BigDecimal("0.10");
    private static final BigDecimal WEIGHT_STABILITY = new BigDecimal("0.10");

    @Transactional
    public TrustScore calculateTrustScore(Long msmeId) {
        log.info("Calculating trust score for MSME ID: {}", msmeId);

        // Get predictions from AI Engine
        AIEngineResponse aiResponse = aiEngineClient.getPredictions(msmeId);

        // Calculate weighted final score
        BigDecimal finalScore = calculateWeightedScore(aiResponse);

        // Save or update trust score
        TrustScore trustScore = trustScoreRepository.findByMsmeId(msmeId)
                .orElse(new TrustScore());
        trustScore.setMsmeId(msmeId);
        trustScore.setFinancialHealth(aiResponse.getFinancialHealth());
        trustScore.setOnlineReputation(aiResponse.getOnlineReputation());
        trustScore.setComplianceScore(aiResponse.getComplianceScore());
        trustScore.setRelationshipRisk(aiResponse.getRelationshipRisk());
        trustScore.setGeoActivity(aiResponse.getGeoActivity());
        trustScore.setStabilityIndex(aiResponse.getStabilityIndex());
        trustScore.setFinalScore(finalScore);
        trustScore.setStatus(TrustScore.ScoreStatus.CALCULATED);

        TrustScore saved = trustScoreRepository.save(trustScore);
        log.info("Trust score calculated for MSME ID: {} - Final Score: {}", msmeId, finalScore);

        // Publish TRUST_SCORE_READY event
        Map<String, Object> event = new HashMap<>();
        event.put("msmeId", msmeId);
        event.put("finalScore", finalScore);
        event.put("calculatedAt", java.time.LocalDateTime.now().toString());
        kafkaTemplate.send(TRUST_SCORE_READY_TOPIC, event);
        log.info("Published TRUST_SCORE_READY event for MSME ID: {}", msmeId);

        return saved;
    }

    private BigDecimal calculateWeightedScore(AIEngineResponse aiResponse) {
        BigDecimal score = BigDecimal.ZERO;

        score = score.add(aiResponse.getFinancialHealth().multiply(WEIGHT_FINANCIAL_HEALTH));
        score = score.add(aiResponse.getOnlineReputation().multiply(WEIGHT_ONLINE_REPUTATION));
        score = score.add(aiResponse.getComplianceScore().multiply(WEIGHT_COMPLIANCE));
        score = score.add(aiResponse.getRelationshipRisk().multiply(WEIGHT_RELATIONSHIP_RISK));
        score = score.add(aiResponse.getGeoActivity().multiply(WEIGHT_GEO_ACTIVITY));
        score = score.add(aiResponse.getStabilityIndex().multiply(WEIGHT_STABILITY));

        return score.setScale(2, RoundingMode.HALF_UP);
    }

    @Cacheable(value = "trustScores", key = "#msmeId")
    public TrustScore getTrustScore(Long msmeId) {
        log.info("Fetching trust score for MSME ID: {}", msmeId);
        return trustScoreRepository.findByMsmeId(msmeId)
                .orElseThrow(() -> new RuntimeException("Trust score not found for MSME ID: " + msmeId));
    }
}
