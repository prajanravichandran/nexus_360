package com.tcs.nexus360.graph.repository;

import com.tcs.nexus360.graph.entity.CompanyNode;
import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.data.neo4j.repository.query.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CompanyRepository extends Neo4jRepository<CompanyNode, Long> {
    Optional<CompanyNode> findByMsmeId(Long msmeId);

    @Query("MATCH (c:Company {msmeId: $msmeId})-[r:DIRECTOR_OF|SUPPLIES_TO|TRANSFERS_FUNDS_TO]-(related:Company) RETURN related")
    List<CompanyNode> findRelatedCompanies(Long msmeId);

    @Query("MATCH (c:Company {msmeId: $msmeId}) RETURN count(c) > 0")
    boolean existsByMsmeId(Long msmeId);
}
