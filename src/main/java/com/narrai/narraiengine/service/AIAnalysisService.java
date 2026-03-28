package com.narrai.narraiengine.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.narrai.narraiengine.dto.RelationshipDTO;
import com.narrai.narraiengine.neo4j.entity.PersonNode;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class AIAnalysisService {

    private final ChatClient chatClient;
    private final ObjectMapper objectMapper;

    @Autowired
    public AIAnalysisService(ChatClient.Builder chatClientBuilder, ObjectMapper objectMapper) {
        this.chatClient = chatClientBuilder.build();
        this.objectMapper = objectMapper;
    }

    public List<PersonNode> extractCharacters(String text) {
        String prompt = """
                请分析以下小说文本，提取所有出现的人物实体及其别名。
                
                文本内容：
                %s
                
                请以JSON格式返回结果，格式要求如下：
                {
                  "characters": [
                    {
                      "name": "人物姓名",
                      "aliases": ["别名1", "别名2"],
                      "description": "人物描述"
                    }
                  ]
                }
                确保只返回JSON格式，不要添加其他解释性文字。
                """;

        try {
            String response = chatClient.prompt()
                    .user(String.format(prompt, text))
                    .call()
                    .content();

            JsonNode jsonNode = objectMapper.readTree(response);
            JsonNode charactersNode = jsonNode.get("characters");

            List<PersonNode> characters = new ArrayList<>();
            for (JsonNode characterNode : charactersNode) {
                PersonNode person = new PersonNode();
                person.setName(characterNode.get("name").asText());
                person.setDescription(characterNode.get("description").asText());

                Set<String> aliases = new HashSet<>();
                JsonNode aliasesNode = characterNode.get("aliases");
                if (aliasesNode != null && aliasesNode.isArray()) {
                    for (JsonNode alias : aliasesNode) {
                        aliases.add(alias.asText());
                    }
                }
                person.setAliases(aliases);

                characters.add(person);
            }

            return characters;
        } catch (Exception e) {
            throw new RuntimeException("Error extracting characters: " + e.getMessage(), e);
        }
    }

    public List<RelationshipDTO> extractRelationships(String text) {
        String prompt = """
                请分析以下小说文本，提取人物之间的关系。
                
                文本内容：
                %s
                
                请以JSON格式返回结果，格式要求如下：
                {
                  "relationships": [
                    {
                      "source": "人物A姓名",
                      "target": "人物B姓名",
                      "type": "关系类型（如：父亲、母亲、朋友、敌人、师徒等）"
                    }
                  ]
                }
                确保只返回JSON格式，不要添加其他解释性文字。
                """;

        try {
            String response = chatClient.prompt()
                    .user(String.format(prompt, text))
                    .call()
                    .content();

            JsonNode jsonNode = objectMapper.readTree(response);
            JsonNode relationshipsNode = jsonNode.get("relationships");

            List<RelationshipDTO> relationships = new ArrayList<>();
            for (JsonNode relNode : relationshipsNode) {
                RelationshipDTO rel = new RelationshipDTO();
                rel.setSource(relNode.get("source").asText());
                rel.setTarget(relNode.get("target").asText());
                rel.setType(relNode.get("type").asText());
                relationships.add(rel);
            }

            return relationships;
        } catch (Exception e) {
            throw new RuntimeException("Error extracting relationships: " + e.getMessage(), e);
        }
    }

    public List<PersonNode> analyzePersonalities(String text, List<PersonNode> characters) {
        String characterNames = characters.stream()
                .map(PersonNode::getName)
                .collect(Collectors.joining("、"));

        String prompt = """
                请分析以下小说文本中这些人物的性格：%s
                
                文本内容：
                %s
                
                请以JSON格式返回结果，格式要求如下：
                {
                  "personalities": [
                    {
                      "name": "人物姓名",
                      "personalityTags": ["标签1", "标签2", "标签3"]
                    }
                  ]
                }
                确保只返回JSON格式，不要添加其他解释性文字。
                """;

        try {
            String response = chatClient.prompt()
                    .user(String.format(prompt, characterNames, text))
                    .call()
                    .content();

            JsonNode jsonNode = objectMapper.readTree(response);
            JsonNode personalitiesNode = jsonNode.get("personalities");

            Map<String, Set<String>> personalityMap = new HashMap<>();
            for (JsonNode personalityNode : personalitiesNode) {
                String name = personalityNode.get("name").asText();
                Set<String> tags = new HashSet<>();
                JsonNode tagsNode = personalityNode.get("personalityTags");
                if (tagsNode != null && tagsNode.isArray()) {
                    for (JsonNode tag : tagsNode) {
                        tags.add(tag.asText());
                    }
                }
                personalityMap.put(name, tags);
            }

            // Update characters with personality tags
            for (PersonNode character : characters) {
                Set<String> tags = personalityMap.get(character.getName());
                if (tags != null) {
                    character.setPersonalityTags(tags);
                }
            }

            return characters;
        } catch (Exception e) {
            throw new RuntimeException("Error analyzing personalities: " + e.getMessage(), e);
        }
    }
}
