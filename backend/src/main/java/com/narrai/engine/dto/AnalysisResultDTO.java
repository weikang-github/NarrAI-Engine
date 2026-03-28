package com.narrai.engine.dto;

import lombok.Data;
import java.util.ArrayList;
import java.util.List;

@Data
public class AnalysisResultDTO {
    private Long taskId;
    private List<CharacterDTO> characters = new ArrayList<>();
    private List<RelationDTO> relations = new ArrayList<>();
}
