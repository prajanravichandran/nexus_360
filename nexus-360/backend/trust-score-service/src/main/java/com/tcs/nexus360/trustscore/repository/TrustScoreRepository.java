package com.tcs.nexus360.trustscore.repository;

import com.tcs.nexus360.trustscore.entity.TrustScore;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TrustScoreRepository extends JpaRepository<TrustScore, Long> {
    Optional<TrustScore> findByMsmeId(Long msmeId);
}
