package com.narrai.narraiengine.neo4j.entity;

import lombok.Data;
import org.springframework.data.neo4j.core.schema.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Node("Person")
@Data
public class PersonNode {

    @Id
    @GeneratedValue
    private Long id;

    @Property("name")
    private String name;

    @Property("aliases")
    private Set<String> aliases;

    @Property("description")
    private String description;

    @Property("personalityTags")
    private Set<String> personalityTags;

    @Relationship(type = "HAS_RELATIONSHIP_WITH", direction = Relationship.Direction.OUTGOING)
    private List<PersonRelationship> relationships = new ArrayList<>();

    public PersonNode() {
    }

    public PersonNode(String name) {
        this.name = name;
    }

    public void addRelationship(PersonNode target, String relationshipType) {
        PersonRelationship relationship = new PersonRelationship(this, target, relationshipType);
        this.relationships.add(relationship);
    }
}
