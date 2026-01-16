package com.tcs.nexus360.subsidy.consumer;

import com.tcs.nexus360.common.event.MSMEOnboardedEvent;
import com.tcs.nexus360.subsidy.service.SubsidyAnalyzerService;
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

    private final SubsidyAnalyzerService subsidyAnalyzerService;

    @KafkaListener(topics = "msme-onboarded", groupId = "subsidy-analyzer-service-group")
    public void consume(MSMEOnboardedEvent event) {
        log.info("Received MSME_ONBOARDED event for subsidy analysis - MSME ID: {}", event.getMsmeId());
        try {
            subsidyAnalyzerService.analyzeSubsidyClaims(event.getMsmeId());
        } catch (Exception e) {
            log.error("Error analyzing subsidy for MSME ID: {}", event.getMsmeId(), e);
        }
    }
}
