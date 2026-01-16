package com.tcs.nexus360.subsidy.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

/**
 * Subsidy Analyzer Service - Analyzes subsidy claims using Isolation Forest
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class SubsidyAnalyzerService {

    private final KafkaTemplate<String, Map<String, Object>> kafkaTemplate;
    private final RestTemplate restTemplate;

    @Value("${ai.engine.url:http://localhost:8000}")
    private String aiEngineUrl;

    private static final String SUBSIDY_ANALYZED_TOPIC = "subsidy-analyzed";

    public void analyzeSubsidyClaims(Long msmeId) {
        log.info("Analyzing subsidy claims for MSME ID: {}", msmeId);

        try {
            // Call AI Engine for Isolation Forest analysis
            String url = aiEngineUrl + "/predict/subsidy-anomaly?msme_id=" + msmeId;
            Map<String, Object> aiResponse = restTemplate.getForObject(url, Map.class);
            
            boolean isAnomaly = aiResponse != null && 
                Boolean.TRUE.equals(aiResponse.get("isAnomaly"));
            double anomalyScore = aiResponse != null && aiResponse.get("anomalyScore") != null
                ? ((Number) aiResponse.get("anomalyScore")).doubleValue() : 0.0;

            log.info("Subsidy analysis completed for MSME ID: {} - Anomaly: {}", msmeId, isAnomaly);

            // Publish SUBSIDY_ANALYZED event
            Map<String, Object> event = new HashMap<>();
            event.put("msmeId", msmeId);
            event.put("isAnomaly", isAnomaly);
            event.put("anomalyScore", anomalyScore);
            event.put("analyzedAt", java.time.LocalDateTime.now().toString());
            kafkaTemplate.send(SUBSIDY_ANALYZED_TOPIC, event);
            log.info("Published SUBSIDY_ANALYZED event for MSME ID: {}", msmeId);
        } catch (Exception e) {
            log.error("Error calling AI Engine for subsidy analysis", e);
            // Publish event with default values
            Map<String, Object> event = new HashMap<>();
            event.put("msmeId", msmeId);
            event.put("isAnomaly", false);
            event.put("anomalyScore", 0.0);
            event.put("analyzedAt", java.time.LocalDateTime.now().toString());
            kafkaTemplate.send(SUBSIDY_ANALYZED_TOPIC, event);
        }
    }
}
