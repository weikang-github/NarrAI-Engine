package com.narrai.engine.dto;

import com.narrai.engine.model.neo4j.CharacterNode;
import lombok.Data;
import java.util.ArrayList;
import java.util.List;

@Data
public class CharacterDTO {
    private Long id;
    private String name;
    private List<String> aliases = new ArrayList<>();
    private String description;
    private List<String> personalityTraits = new ArrayList<>();
    private String gender;
    private String importance;
    private Integer appearanceCount;
    private String firstAppearance;

    public static CharacterDTO from(CharacterNode node) {
        CharacterDTO dto = new CharacterDTO();
        dto.setId(node.getId());
        dto.setName(node.getName());
        dto.setAliases(node.getAliases());
        dto.setDescription(node.getDescription());
        dto.setPersonalityTraits(node.getPersonalityTraits());
        dto.setGender(node.getGender());
        dto.setImportance(node.getImportance());
        dto.setAppearanceCount(node.getAppearanceCount());
        dto.setFirstAppearance(node.getFirstAppearance());
        return dto;
    }
}
