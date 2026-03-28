package com.narrai.narraiengine.controller;

import com.narrai.narraiengine.dto.AnalysisRequest;
import com.narrai.narraiengine.dto.RelationshipDTO;
import com.narrai.narraiengine.neo4j.entity.PersonNode;
import com.narrai.narraiengine.service.AIAnalysisService;
import com.narrai.narraiengine.service.GraphService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/analysis")
@CrossOrigin(origins = "*")
public class AnalysisController {

    @Autowired
    private AIAnalysisService aiAnalysisService;

    @Autowired
    private GraphService graphService;

    @PostMapping("/process")
    public ResponseEntity<Map<String, Object>> processText(@RequestBody AnalysisRequest request) {
        Map<String, Object> response = new HashMap<>();

        try {
            String text = request.getText();

            // Extract characters
            List<PersonNode> characters = aiAnalysisService.extractCharacters(text);

            // Analyze personalities
            characters = aiAnalysisService.analyzePersonalities(text, characters);

            // Extract relationships
            List<RelationshipDTO> relationships = aiAnalysisService.extractRelationships(text);

            // Build graph
            graphService.buildGraph(characters, relationships);

            response.put("success", true);
            response.put("message", "Text processed successfully");
            response.put("characters", characters);
            response.put("relationships", relationships);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error processing text: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }

    @GetMapping("/characters")
    public ResponseEntity<Map<String, Object>> getAllCharacters() {
        Map<String, Object> response = new HashMap<>();

        try {
            List<PersonNode> characters = graphService.getAllPersons();
            response.put("success", true);
            response.put("data", characters);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error getting characters: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }

    @GetMapping("/characters/{name}")
    public ResponseEntity<Map<String, Object>> getCharacterByName(@PathVariable String name) {
        Map<String, Object> response = new HashMap<>();

        try {
            PersonNode character = graphService.getPersonByName(name);
            if (character != null) {
                response.put("success", true);
                response.put("data", character);
                return ResponseEntity.ok(response);
            } else {
                response.put("success", false);
                response.put("message", "Character not found");
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error getting character: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
}
