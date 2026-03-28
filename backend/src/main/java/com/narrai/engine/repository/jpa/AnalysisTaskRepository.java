package com.narrai.engine.repository.jpa;

import com.narrai.engine.model.jpa.AnalysisTask;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AnalysisTaskRepository extends JpaRepository<AnalysisTask, Long> {
    List<AnalysisTask> findByStatusOrderByCreatedAtDesc(String status);
    List<AnalysisTask> findAllByOrderByCreatedAtDesc();
}
