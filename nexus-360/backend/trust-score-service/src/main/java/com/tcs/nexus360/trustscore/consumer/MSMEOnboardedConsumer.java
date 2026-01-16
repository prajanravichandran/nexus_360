package com.tcs.nexus360.trustscore.consumer;

import com.tcs.nexus360.common.event.MSMEOnboardedEvent;
import com.tcs.nexus360.trustscore.service.TrustScoreService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Kafka Consumer for MSME_ONBOARDED event
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class MSMEOnboardedConsumer {

    private final TrustScoreService trustScoreService;

    @KafkaListener(topics = "msme-onboarded", groupId = "trust-score-service-group")
    public void consume(MSMEOnboardedEvent event) {
        log.info("Received MSME_ONBOARDED event for MSME ID: {}", event.getMsmeId());
        try {
            trustScoreService.calculateTrustScore(event.getMsmeId());
        } catch (Exception e) {
            log.error("Error processing MSME_ONBOARDED event for MSME ID: {}", event.getMsmeId(), e);
        }
    }
}
