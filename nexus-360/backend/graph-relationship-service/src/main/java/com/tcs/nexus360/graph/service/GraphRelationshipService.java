package com.tcs.nexus360.graph.service;

import com.tcs.nexus360.common.event.MSMEOnboardedEvent;
import com.tcs.nexus360.graph.entity.CompanyNode;
import com.tcs.nexus360.graph.repository.CompanyRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.neo4j.core.Neo4jTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

/**
 * Graph Relationship Service - Detects shell companies, circular trading, shared directors
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class GraphRelationshipService {

    private final CompanyRepository companyRepository;
    private final Neo4jTemplate neo4jTemplate;
    private final KafkaTemplate<String, Map<String, Object>> kafkaTemplate;

    private static final String GRAPH_RISK_DONE_TOPIC = "graph-risk-done";

    @Transactional
    public void analyzeGraphRelationships(Long msmeId, String companyName, String pan, String gstin) {
        log.info("Analyzing graph relationships for MSME ID: {}", msmeId);

        // Create or update company node
        CompanyNode company = companyRepository.findByMsmeId(msmeId)
                .orElse(new CompanyNode());
        company.setMsmeId(msmeId);
        company.setCompanyName(companyName);
        company.setPan(pan);
        company.setGstin(gstin);
        companyRepository.save(company);

        // Detect relationships (simplified - in production, would query external data sources)
        detectSharedDirectors(msmeId, pan);
        detectCircularTrading(msmeId);
        detectShellCompanies(msmeId);

        // Calculate relationship risk score (0-1)
        double relationshipRisk = calculateRelationshipRisk(msmeId);

        log.info("Graph analysis completed for MSME ID: {} - Risk Score: {}", msmeId, relationshipRisk);

        // Publish GRAPH_RISK_DONE event
        Map<String, Object> event = new HashMap<>();
        event.put("msmeId", msmeId);
        event.put("relationshipRisk", relationshipRisk);
        event.put("hasSharedDirectors", hasSharedDirectors(msmeId));
        event.put("hasCircularTrading", hasCircularTrading(msmeId));
        event.put("analyzedAt", java.time.LocalDateTime.now().toString());
        kafkaTemplate.send(GRAPH_RISK_DONE_TOPIC, event);
        log.info("Published GRAPH_RISK_DONE event for MSME ID: {}", msmeId);
    }

    private void detectSharedDirectors(Long msmeId, String pan) {
        // Query for companies with shared directors (simplified)
        String query = "MATCH (c1:Company {msmeId: $msmeId}) " +
                "MATCH (c2:Company) " +
                "WHERE c2.msmeId <> $msmeId AND c2.pan = $pan " +
                "MERGE (c1)-[:SHARED_DIRECTOR]->(c2)";
        neo4jTemplate.query(query, Map.of("msmeId", msmeId, "pan", pan)).forEach(System.out::println);
    }

    private void detectCircularTrading(Long msmeId) {
        // Detect circular trading patterns (simplified)
        String query = "MATCH path = (c1:Company {msmeId: $msmeId})-[*3..5]-(c1) " +
                "WHERE ALL(r IN relationships(path) WHERE type(r) = 'SUPPLIES_TO') " +
                "RETURN path";
        // In production, would analyze cycles and flag suspicious patterns
    }

    private void detectShellCompanies(Long msmeId) {
        // Detect shell company patterns (simplified)
        // Would check for companies with minimal transactions, shared addresses, etc.
    }

    private double calculateRelationshipRisk(Long msmeId) {
        // Simplified risk calculation
        // In production, would use Graph ML (PageRank, Community Detection, Node2Vec)
        boolean hasShared = hasSharedDirectors(msmeId);
        boolean hasCircular = hasCircularTrading(msmeId);
        
        if (hasShared && hasCircular) return 0.9;
        if (hasShared || hasCircular) return 0.6;
        return 0.3; // Low risk
    }

    private boolean hasSharedDirectors(Long msmeId) {
        // Simplified check
        return false; // Would query graph in production
    }

    private boolean hasCircularTrading(Long msmeId) {
        // Simplified check
        return false; // Would query graph in production
    }
}
