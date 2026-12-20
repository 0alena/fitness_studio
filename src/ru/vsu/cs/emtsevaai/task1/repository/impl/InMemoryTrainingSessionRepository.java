package ru.vsu.cs.emtsevaai.task1.repository.impl;

import ru.vsu.cs.emtsevaai.task1.entity.TrainingSession;
import ru.vsu.cs.emtsevaai.task1.entity.enums.SessionStatus;
import ru.vsu.cs.emtsevaai.task1.repository.TrainingSessionRepository;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

public class InMemoryTrainingSessionRepository
        extends AbstractInMemoryRepository<TrainingSession>
        implements TrainingSessionRepository {

    @Override
    public List<TrainingSession> findByWorkoutTypeName(String name) {
        return findAll().stream()
                .filter(session -> session.getWorkoutType() != null)
                .filter(session -> name.equalsIgnoreCase(
                        session.getWorkoutType().getName()
                ))
                .sorted(Comparator.comparing(TrainingSession::getStartsAt))
                .toList();
    }

    @Override
    public List<TrainingSession> findReadyToComplete(LocalDateTime now) {
        return findAll().stream()
                .filter(session ->
                        session.getStatus() == SessionStatus.PLANNED
                )
                .filter(session -> session.getEndsAt() != null)
                .filter(session -> !session.getEndsAt().isAfter(now))
                .sorted(Comparator.comparing(TrainingSession::getStartsAt))
                .toList();
    }
}