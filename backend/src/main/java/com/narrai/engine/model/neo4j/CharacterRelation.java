package com.narrai.engine.model.neo4j;

import org.springframework.data.neo4j.core.schema.*;
import lombok.Data;

@Data
@RelationshipProperties
public class CharacterRelation {
    @Id
    @GeneratedValue
    private Long id;
    
    private String relationType;
    private String description;
    private Integer strength;
    
    @TargetNode
    private CharacterNode targetCharacter;
    
    private CharacterNode sourceCharacter;
}
