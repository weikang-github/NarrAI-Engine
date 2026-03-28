package com.narrai.engine.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.narrai.engine.dto.*;
import com.narrai.engine.model.neo4j.*;
import com.narrai.engine.repository.neo4j.CharacterRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@Service
@RequiredArgsConstructor
public class CharacterAnalysisService {
    private final ChatClient chatClient;
    private final CharacterRepository characterRepository;
    private final ObjectMapper objectMapper;

    private static final String ANALYSIS_PROMPT = """
        请分析以下小说文本，完成以下任务：
        1. 识别所有出现的人物，包括他们的别名
        2. 分析人物之间的关系
        3. 分析每个人物的性格特点
        4. 按以下JSON格式返回结果：
        
        {
          "characters": [
            {
              "name": "人物姓名",
              "aliases": ["别名1", "别名2"],
              "description": "人物描述",
              "personalityTraits": ["性格特点1", "性格特点2"],
              "gender": "男/女",
              "importance": "主角/次要/配角",
              "appearanceCount": 出现次数
            }
          ],
          "relations": [
            {
              "source": "源人物",
              "target": "目标人物",
              "relationType": "关系类型(如:父子,夫妻,朋友,敌人等)",
              "description": "关系描述",
              "strength": 关系强度(1-10)
            }
          ]
        }
        
        文本内容：
        %s
        """;

    @Transactional
    public AnalysisResultDTO analyzeText(String text, String taskId) {
        String prompt = String.format(ANALYSIS_PROMPT, text);
        
        String response = chatClient.prompt()
                .user(prompt)
                .call()
                .content();
        
        AnalysisResultDTO result = parseAIResponse(response, text);
        saveToNeo4j(result, taskId);
        return result;
    }

    private AnalysisResultDTO parseAIResponse(String response, String text) {
        try {
            String json = extractJsonFromResponse(response);
            return objectMapper.readValue(json, AnalysisResultDTO.class);
        } catch (Exception e) {
            log.error("解析AI响应失败", e);
            return parseWithHeuristically(text);
        }
    }

    private String extractJsonFromResponse(String response) {
        Pattern pattern = Pattern.compile("\\{[\\s\\S]*\\}");
        Matcher matcher = pattern.matcher(response);
        if (matcher.find()) {
            return matcher.group();
        }
        return response;
    }

    private AnalysisResultDTO parseWithHeuristically(String text) {
        AnalysisResultDTO result = new AnalysisResultDTO();
        Map<String, CharacterDTO> characterMap = new HashMap<>();
        
        Pattern namePattern = Pattern.compile("([\\u4e00-\\u9fa5]{2,4}(?:·[\\u4e00-\\u9fa5]{2,4})*)");
        Matcher matcher = namePattern.matcher(text);
        
        while (matcher.find()) {
            String name = matcher.group();
            if (isValidName(name)) {
                characterMap.computeIfAbsent(name, k -> {
                    CharacterDTO dto = new CharacterDTO();
                    dto.setName(name);
                    dto.setAliases(new ArrayList<>());
                    dto.setDescription("");
                    dto.setPersonalityTraits(new ArrayList<>());
                    dto.setGender("未知");
                    dto.setImportance("配角");
                    dto.setAppearanceCount(1);
                    return dto;
                });
            }
        }
        
        result.setCharacters(new ArrayList<>(characterMap.values()));
        result.setRelations(new ArrayList<>());
        
        return result;
    }

    private boolean isValidName(String name) {
        if (name.length() < 2 || name.length() > 10) return false;
        Set<String> stopWords = new HashSet<>(Arrays.asList(
            "的", "了", "是", "在", "和", "与", "或", "但", "而", "也", "都", "就", "又", "还", "却", "所", "之", "以", "于", 
            "上", "下", "中", "前", "后", "左", "右", "里", "外", "内", "间", "时", "地", "人", "物", "事", "情", "心", "意", 
            "思", "想", "法", "感", "知", "道", "理", "说", "话", "看", "见", "听", "闻", "吃", "喝", "走", "跑", "跳", "飞"
        ));
        return !stopWords.contains(name);
    }

    private void saveToNeo4j(AnalysisResultDTO result, String taskId) {
        Map<String, CharacterNode> nodeMap = new HashMap<>();
        
        for (CharacterDTO dto : result.getCharacters()) {
            CharacterNode node = new CharacterNode();
            node.setTaskId(taskId);
            node.setName(dto.getName());
            node.setAliases(dto.getAliases() != null ? dto.getAliases() : new ArrayList<>());
            node.setDescription(dto.getDescription());
            node.setPersonalityTraits(dto.getPersonalityTraits() != null ? dto.getPersonalityTraits() : new ArrayList<>());
            node.setGender(dto.getGender());
            node.setImportance(dto.getImportance());
            node.setAppearanceCount(dto.getAppearanceCount());
            node = characterRepository.save(node);
            nodeMap.put(dto.getName(), node);
        }
        
        for (RelationDTO relDto : result.getRelations()) {
            CharacterNode source = nodeMap.get(relDto.getSource());
            CharacterNode target = nodeMap.get(relDto.getTarget());
            if (source != null && target != null) {
                CharacterRelation relation = new CharacterRelation();
                relation.setRelationType(relDto.getRelationType());
                relation.setDescription(relDto.getDescription());
                relation.setStrength(relDto.getStrength());
                relation.setTargetCharacter(target);
                source.getRelations().add(relation);
                characterRepository.save(source);
            }
        }
    }

    public List<CharacterNode> getAllCharacters() {
        return characterRepository.findAll();
    }

    public List<CharacterNode> getCharactersByTaskId(String taskId) {
        return characterRepository.findByTaskId(taskId);
    }

    public Optional<CharacterNode> getCharacterById(Long id) {
        return characterRepository.findById(id);
    }

    public List<CharacterNode> searchCharacters(String keyword) {
        return characterRepository.searchCharacters(keyword);
    }
}
