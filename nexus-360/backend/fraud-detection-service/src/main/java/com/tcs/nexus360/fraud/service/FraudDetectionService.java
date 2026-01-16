package com.tcs.nexus360.fraud.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

/**
 * Fraud Detection Service - Flags suspicious financial activities
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class FraudDetectionService {

    private final KafkaTemplate<String, Map<String, Object>> kafkaTemplate;
    private static final String FRAUD_CHECK_DONE_TOPIC = "fraud-check-done";
    private final Random random = new Random();

    public void performFraudCheck(Long msmeId) {
        log.info("Performing fraud check for MSME ID: {}", msmeId);

        // Simulate fraud detection logic
        // In production, this would analyze transaction patterns, velocity checks, etc.
        boolean isSuspicious = random.nextDouble() < 0.1; // 10% chance of flagging
        String riskLevel = isSuspicious ? "HIGH" : "LOW";
        String details = isSuspicious 
            ? "Unusual transaction patterns detected" 
            : "No suspicious activity detected";

        log.info("Fraud check completed for MSME ID: {} - Risk Level: {}", msmeId, riskLevel);

        // Publish FRAUD_CHECK_DONE event
        Map<String, Object> event = new HashMap<>();
        event.put("msmeId", msmeId);
        event.put("riskLevel", riskLevel);
        event.put("isSuspicious", isSuspicious);
        event.put("details", details);
        event.put("checkedAt", java.time.LocalDateTime.now().toString());
        kafkaTemplate.send(FRAUD_CHECK_DONE_TOPIC, event);
        log.info("Published FRAUD_CHECK_DONE event for MSME ID: {}", msmeId);
    }
}
