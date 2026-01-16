package com.tcs.nexus360.common.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Kafka event published when MSME is onboarded
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MSMEOnboardedEvent {
    private Long msmeId;
    private String companyName;
    private String ownerName;
    private String pan;
    private String gstin;
    private String email;
    private LocalDateTime onboardedAt;
}
