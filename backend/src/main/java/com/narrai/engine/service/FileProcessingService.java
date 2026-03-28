package com.narrai.engine.service;

import com.narrai.engine.dto.AnalysisResultDTO;
import com.narrai.engine.model.jpa.AnalysisTask;
import com.narrai.engine.repository.jpa.AnalysisTaskRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class FileProcessingService {
    private final AnalysisTaskRepository analysisTaskRepository;
    private final CharacterAnalysisService characterAnalysisService;

    @Transactional
    public AnalysisTask createTask(MultipartFile file) throws IOException {
        AnalysisTask task = new AnalysisTask();
        task.setFileName(file.getOriginalFilename());
        task.setFileSize(file.getSize());
        task.setStatus("PENDING");
        
        String content = new String(file.getBytes(), StandardCharsets.UTF_8);
        task.setOriginalText(content);
        
        return analysisTaskRepository.save(task);
    }

    @Async
    @Transactional
    public void processTaskAsync(Long taskId) {
        Optional<AnalysisTask> taskOpt = analysisTaskRepository.findById(taskId);
        if (taskOpt.isEmpty()) {
            log.error("任务不存在: {}", taskId);
            return;
        }
        
        AnalysisTask task = taskOpt.get();
        task.setStatus("PROCESSING");
        analysisTaskRepository.save(task);
        
        try {
            AnalysisResultDTO result = characterAnalysisService.analyzeText(task.getOriginalText(), taskId.toString());
            
            task.setStatus("COMPLETED");
            task.setCompletedAt(LocalDateTime.now());
            task.setCharacterCount(result.getCharacters().size());
            task.setRelationCount(result.getRelations().size());
            analysisTaskRepository.save(task);
            
            log.info("任务处理完成: {}", taskId);
        } catch (Exception e) {
            log.error("任务处理失败: {}", taskId, e);
            task.setStatus("FAILED");
            task.setErrorMessage(e.getMessage());
            analysisTaskRepository.save(task);
        }
    }

    public List<AnalysisTask> getAllTasks() {
        return analysisTaskRepository.findAllByOrderByCreatedAtDesc();
    }

    public Optional<AnalysisTask> getTaskById(Long id) {
        return analysisTaskRepository.findById(id);
    }

    public List<AnalysisTask> getTasksByStatus(String status) {
        return analysisTaskRepository.findByStatusOrderByCreatedAtDesc(status);
    }
}
