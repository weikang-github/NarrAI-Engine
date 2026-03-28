package com.narrai.engine.controller;

import com.narrai.engine.dto.AnalysisResultDTO;
import com.narrai.engine.dto.CharacterDTO;
import com.narrai.engine.dto.RelationDTO;
import com.narrai.engine.model.jpa.AnalysisTask;
import com.narrai.engine.model.neo4j.CharacterNode;
import com.narrai.engine.service.CharacterAnalysisService;
import com.narrai.engine.service.FileProcessingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:5173")
public class FileUploadController {
    private final FileProcessingService fileProcessingService;
    private final CharacterAnalysisService characterAnalysisService;

    @PostMapping("/upload")
    public ResponseEntity<Map<String, Object>> uploadFile(@RequestParam("file") MultipartFile file) {
        try {
            if (file.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "文件不能为空"));
            }
            
            AnalysisTask task = fileProcessingService.createTask(file);
            fileProcessingService.processTaskAsync(task.getId());
            
            return ResponseEntity.ok(Map.of(
                "id", task.getId().toString(),
                "fileName", task.getFileName(),
                "status", task.getStatus(),
                "createdAt", task.getCreatedAt().toString()
            ));
        } catch (IOException e) {
            return ResponseEntity.badRequest().body(Map.of("error", "文件读取失败: " + e.getMessage()));
        }
    }

    @GetMapping("/tasks")
    public ResponseEntity<List<Map<String, Object>>> getAllTasks() {
        List<AnalysisTask> tasks = fileProcessingService.getAllTasks();
        List<Map<String, Object>> result = tasks.stream().map(task -> Map.of(
            "id", task.getId().toString(),
            "fileName", task.getFileName(),
            "status", task.getStatus(),
            "createdAt", task.getCreatedAt().toString(),
            "completedAt", task.getCompletedAt() != null ? task.getCompletedAt().toString() : null
        )).toList();
        return ResponseEntity.ok(result);
    }

    @GetMapping("/tasks/{id}")
    public ResponseEntity<Map<String, Object>> getTaskById(@PathVariable Long id) {
        Optional<AnalysisTask> taskOpt = fileProcessingService.getTaskById(id);
        if (taskOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        
        AnalysisTask task = taskOpt.get();
        Map<String, Object> result = Map.of(
            "id", task.getId().toString(),
            "fileName", task.getFileName(),
            "status", task.getStatus(),
            "createdAt", task.getCreatedAt().toString(),
            "completedAt", task.getCompletedAt() != null ? task.getCompletedAt().toString() : null,
            "errorMessage", task.getErrorMessage() != null ? task.getErrorMessage() : null
        );
        return ResponseEntity.ok(result);
    }

    @GetMapping("/tasks/{id}/graph")
    public ResponseEntity<Map<String, Object>> getTaskGraph(@PathVariable Long id) {
        Optional<AnalysisTask> taskOpt = fileProcessingService.getTaskById(id);
        if (taskOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        
        AnalysisTask task = taskOpt.get();
        if (!"COMPLETED".equals(task.getStatus())) {
            return ResponseEntity.badRequest().body(Map.of("error", "任务尚未完成"));
        }

        List<CharacterNode> characters = characterAnalysisService.getCharactersByTaskId(task.getId().toString());
        List<CharacterDTO> characterDTOs = characters.stream().map(CharacterDTO::from).toList();
        
        List<RelationDTO> relationDTOs = characters.stream()
            .flatMap(c -> c.getRelations().stream()
                .map(rel -> {
                    RelationDTO dto = RelationDTO.from(rel);
                    dto.setSource(c.getName());
                    return dto;
                }))
            .distinct()
            .toList();

        Map<String, Object> result = Map.of(
            "characters", characterDTOs,
            "relations", relationDTOs
        );
        return ResponseEntity.ok(result);
    }
}
