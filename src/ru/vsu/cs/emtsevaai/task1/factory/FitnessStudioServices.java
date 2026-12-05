package ru.vsu.cs.emtsevaai.task1.factory;

import ru.vsu.cs.emtsevaai.task1.service.EnrollmentService;
import ru.vsu.cs.emtsevaai.task1.service.TrainerService;
import ru.vsu.cs.emtsevaai.task1.service.TrainingSessionService;
import ru.vsu.cs.emtsevaai.task1.service.VisitorService;
import ru.vsu.cs.emtsevaai.task1.service.WorkoutTypeService;
import ru.vsu.cs.emtsevaai.task1.service.impl.EnrollmentServiceImpl;
import ru.vsu.cs.emtsevaai.task1.service.impl.TrainerServiceImpl;
import ru.vsu.cs.emtsevaai.task1.service.impl.TrainingSessionServiceImpl;
import ru.vsu.cs.emtsevaai.task1.service.impl.VisitorServiceImpl;
import ru.vsu.cs.emtsevaai.task1.service.impl.WorkoutTypeServiceImpl;

final class FitnessStudioServices {

    final VisitorService visitorService;
    final TrainerService trainerService;
    final WorkoutTypeService workoutTypeService;
    final TrainingSessionService sessionService;
    final EnrollmentService enrollmentService;

    FitnessStudioServices(FitnessStudioRepositories repositories) {
        visitorService = new VisitorServiceImpl(
                repositories.visitorRepository
        );

        trainerService = new TrainerServiceImpl(
                repositories.trainerRepository
        );

        workoutTypeService = new WorkoutTypeServiceImpl(
                repositories.workoutTypeRepository
        );

        sessionService = new TrainingSessionServiceImpl(
                repositories.sessionRepository,
                repositories.enrollmentRepository
        );

        enrollmentService = new EnrollmentServiceImpl(
                repositories.enrollmentRepository,
                repositories.visitorRepository,
                repositories.sessionRepository
        );
    }
}