package com.tcs.nexus360.graph.entity;

import lombok.Data;
import org.springframework.data.neo4j.core.schema.Id;
import org.springframework.data.neo4j.core.schema.Node;
import org.springframework.data.neo4j.core.schema.Property;

/**
 * Neo4j Company Node
 */
@Node("Company")
@Data
public class CompanyNode {
    @Id
    private Long msmeId;

    @Property("companyName")
    private String companyName;

    @Property("pan")
    private String pan;

    @Property("gstin")
    private String gstin;
}
