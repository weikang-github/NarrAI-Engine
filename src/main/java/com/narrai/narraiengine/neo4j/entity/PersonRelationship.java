package com.narrai.narraiengine.neo4j.entity;

import lombok.Data;
import org.springframework.data.neo4j.core.schema.RelationshipId;
import org.springframework.data.neo4j.core.schema.RelationshipProperties;
import org.springframework.data.neo4j.core.schema.TargetNode;

@RelationshipProperties
@Data
public class PersonRelationship {

    @RelationshipId
    private Long id;

    private String type;

    @TargetNode
    private PersonNode target;

    public PersonRelationship() {
    }

    public PersonRelationship(PersonNode source, PersonNode target, String type) {
        this.target = target;
        this.type = type;
    }
}
