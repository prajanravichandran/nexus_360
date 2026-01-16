package com.tcs.nexus360.trustscore.service;

import com.tcs.nexus360.trustscore.dto.AIEngineResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

/**
 * Client to communicate with AI Engine microservice
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AIEngineClient {

    private final RestTemplate restTemplate;

    @Value("${ai.engine.url:http://localhost:8000}")
    private String aiEngineUrl;

    public AIEngineResponse getPredictions(Long msmeId) {
        try {
            String url = aiEngineUrl + "/predict/trust?msme_id=" + msmeId;
            log.info("Calling AI Engine: {}", url);
            AIEngineResponse response = restTemplate.getForObject(url, AIEngineResponse.class);
            log.info("AI Engine response received for MSME ID: {}", msmeId);
            return response;
        } catch (Exception e) {
            log.error("Error calling AI Engine for MSME ID: {}", msmeId, e);
            // Return default scores in case of failure
            return new AIEngineResponse(
                    new java.math.BigDecimal("0.5"),
                    new java.math.BigDecimal("0.5"),
                    new java.math.BigDecimal("0.5"),
                    new java.math.BigDecimal("0.5"),
                    new java.math.BigDecimal("0.5"),
                    new java.math.BigDecimal("0.5")
            );
        }
    }
}
