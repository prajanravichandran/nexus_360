package com.tcs.nexus360.user.repository;

import com.tcs.nexus360.user.entity.MSMEUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<MSMEUser, Long> {
    Optional<MSMEUser> findByEmail(String email);
    Optional<MSMEUser> findByPan(String pan);
    Optional<MSMEUser> findByGstin(String gstin);
    boolean existsByEmail(String email);
    boolean existsByPan(String pan);
    boolean existsByGstin(String gstin);
}
