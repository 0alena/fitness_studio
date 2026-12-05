package ru.vsu.cs.emtsevaai.task1.factory;

import ru.vsu.cs.emtsevaai.task1.repository.impl.InMemoryEnrollmentRepository;
import ru.vsu.cs.emtsevaai.task1.repository.impl.InMemoryTrainerRepository;
import ru.vsu.cs.emtsevaai.task1.repository.impl.InMemoryTrainingSessionRepository;
import ru.vsu.cs.emtsevaai.task1.repository.impl.InMemoryVisitorRepository;
import ru.vsu.cs.emtsevaai.task1.repository.impl.InMemoryWorkoutTypeRepository;

final class FitnessStudioRepositories {

    final InMemoryVisitorRepository visitorRepository;
    final InMemoryTrainingSessionRepository sessionRepository;
    final InMemoryEnrollmentRepository enrollmentRepository;
    final InMemoryTrainerRepository trainerRepository;
    final InMemoryWorkoutTypeRepository workoutTypeRepository;

    FitnessStudioRepositories() {
        visitorRepository = new InMemoryVisitorRepository();
        sessionRepository = new InMemoryTrainingSessionRepository();
        enrollmentRepository = new InMemoryEnrollmentRepository();
        trainerRepository = new InMemoryTrainerRepository();
        workoutTypeRepository = new InMemoryWorkoutTypeRepository();
    }
}