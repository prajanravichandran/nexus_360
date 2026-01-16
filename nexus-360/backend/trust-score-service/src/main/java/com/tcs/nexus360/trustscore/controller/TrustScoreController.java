package com.tcs.nexus360.trustscore.controller;

import com.tcs.nexus360.trustscore.entity.TrustScore;
import com.tcs.nexus360.trustscore.service.TrustScoreService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Trust Score Controller
 */
@RestController
@RequestMapping("/api/trust")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class TrustScoreController {

    private final TrustScoreService trustScoreService;

    @GetMapping("/{msmeId}")
    public ResponseEntity<TrustScore> getTrustScore(@PathVariable Long msmeId) {
        log.info("Request for trust score - MSME ID: {}", msmeId);
        TrustScore trustScore = trustScoreService.getTrustScore(msmeId);
        return ResponseEntity.ok(trustScore);
    }

    @PostMapping("/calculate/{msmeId}")
    public ResponseEntity<TrustScore> calculateTrustScore(@PathVariable Long msmeId) {
        log.info("Request to calculate trust score - MSME ID: {}", msmeId);
        TrustScore trustScore = trustScoreService.calculateTrustScore(msmeId);
        return ResponseEntity.ok(trustScore);
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Trust Score Service is running");
    }
}
