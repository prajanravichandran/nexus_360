package com.tcs.nexus360.graph.consumer;

import com.tcs.nexus360.common.event.MSMEOnboardedEvent;
import com.tcs.nexus360.graph.service.GraphRelationshipService;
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

    private final GraphRelationshipService graphRelationshipService;

    @KafkaListener(topics = "msme-onboarded", groupId = "graph-relationship-service-group")
    public void consume(MSMEOnboardedEvent event) {
        log.info("Received MSME_ONBOARDED event for graph analysis - MSME ID: {}", event.getMsmeId());
        try {
            graphRelationshipService.analyzeGraphRelationships(
                    event.getMsmeId(),
                    event.getCompanyName(),
                    event.getPan(),
                    event.getGstin()
            );
        } catch (Exception e) {
            log.error("Error analyzing graph relationships for MSME ID: {}", event.getMsmeId(), e);
        }
    }
}
