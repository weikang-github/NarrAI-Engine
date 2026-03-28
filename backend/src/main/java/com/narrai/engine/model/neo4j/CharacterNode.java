package com.narrai.engine.model.neo4j;

import org.springframework.data.neo4j.core.schema.*;
import lombok.Data;
import java.util.ArrayList;
import java.util.List;

@Data
@Node("Character")
public class CharacterNode {
    @Id
    @GeneratedValue
    private Long id;
    
    private String taskId;
    private String name;
    private List<String> aliases = new ArrayList<>();
    private String description;
    private List<String> personalityTraits = new ArrayList<>();
    private String gender;
    private String importance;
    private Integer appearanceCount;
    private String firstAppearance;
    
    @Relationship(type = "HAS_RELATION", direction = Relationship.Direction.OUTGOING)
    private List<CharacterRelation> relations = new ArrayList<>();
    
    public void addAlias(String alias) {
        if (!this.aliases.contains(alias)) {
            this.aliases.add(alias);
        }
    }
    
    public void addPersonalityTrait(String trait) {
        if (!this.personalityTraits.contains(trait)) {
            this.personalityTraits.add(trait);
        }
    }
}
