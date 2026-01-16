package com.tcs.nexus360.fraud.consumer;

import com.tcs.nexus360.common.event.MSMEOnboardedEvent;
import com.tcs.nexus360.fraud.service.FraudDetectionService;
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

    private final FraudDetectionService fraudDetectionService;

    @KafkaListener(topics = "msme-onboarded", groupId = "fraud-detection-service-group")
    public void consume(MSMEOnboardedEvent event) {
        log.info("Received MSME_ONBOARDED event for fraud check - MSME ID: {}", event.getMsmeId());
        try {
            fraudDetectionService.performFraudCheck(event.getMsmeId());
        } catch (Exception e) {
            log.error("Error performing fraud check for MSME ID: {}", event.getMsmeId(), e);
        }
    }
}
