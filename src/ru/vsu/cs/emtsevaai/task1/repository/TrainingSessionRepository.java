package ru.vsu.cs.emtsevaai.task1.repository;

import ru.vsu.cs.emtsevaai.task1.entity.TrainingSession;

import java.time.LocalDateTime;
import java.util.List;

public interface TrainingSessionRepository
        extends AbstractRepository<TrainingSession> {

    List<TrainingSession> findByWorkoutTypeName(String name);

    List<TrainingSession> findReadyToComplete(LocalDateTime now);
}