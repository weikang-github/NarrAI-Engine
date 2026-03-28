package com.narrai.engine.dto;

import com.narrai.engine.model.neo4j.CharacterRelation;
import lombok.Data;

@Data
public class RelationDTO {
    private Long id;
    private String source;
    private String target;
    private String relationType;
    private String description;
    private Integer strength;

    public static RelationDTO from(CharacterRelation relation) {
        RelationDTO dto = new RelationDTO();
        dto.setId(relation.getId());
        dto.setTarget(relation.getTargetCharacter().getName());
        dto.setRelationType(relation.getRelationType());
        dto.setDescription(relation.getDescription());
        dto.setStrength(relation.getStrength());
        return dto;
    }
}
