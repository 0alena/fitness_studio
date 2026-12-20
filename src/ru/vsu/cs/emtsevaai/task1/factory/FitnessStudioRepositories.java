package ru.vsu.cs.emtsevaai.task1.factory;

import ru.vsu.cs.emtsevaai.task1.entity.Enrollment;
import ru.vsu.cs.emtsevaai.task1.entity.Trainer;
import ru.vsu.cs.emtsevaai.task1.repository.TrainingSessionRepository;
import ru.vsu.cs.emtsevaai.task1.entity.Visitor;
import ru.vsu.cs.emtsevaai.task1.entity.WorkoutType;
import ru.vsu.cs.emtsevaai.task1.repository.AbstractRepository;
import ru.vsu.cs.emtsevaai.task1.repository.jdbc.JdbcEnrollmentRepository;
import ru.vsu.cs.emtsevaai.task1.repository.jdbc.JdbcTrainerRepository;
import ru.vsu.cs.emtsevaai.task1.repository.jdbc.JdbcTrainingSessionRepository;
import ru.vsu.cs.emtsevaai.task1.repository.jdbc.JdbcVisitorRepository;
import ru.vsu.cs.emtsevaai.task1.repository.jdbc.JdbcWorkoutTypeRepository;

import javax.sql.DataSource;

final class FitnessStudioRepositories {

    final AbstractRepository<Visitor> visitorRepository;
    final TrainingSessionRepository sessionRepository;
    final AbstractRepository<Enrollment> enrollmentRepository;
    final AbstractRepository<Trainer> trainerRepository;
    final AbstractRepository<WorkoutType> workoutTypeRepository;

    FitnessStudioRepositories(DataSource dataSource) {
        JdbcTrainerRepository jdbcTrainerRepository =
                new JdbcTrainerRepository(dataSource);

        JdbcVisitorRepository jdbcVisitorRepository =
                new JdbcVisitorRepository(dataSource);

        JdbcWorkoutTypeRepository jdbcWorkoutTypeRepository =
                new JdbcWorkoutTypeRepository(dataSource);

        JdbcTrainingSessionRepository jdbcTrainingSessionRepository =
                new JdbcTrainingSessionRepository(
                        dataSource,
                        jdbcTrainerRepository,
                        jdbcWorkoutTypeRepository
                );

        JdbcEnrollmentRepository jdbcEnrollmentRepository =
                new JdbcEnrollmentRepository(
                        dataSource,
                        jdbcVisitorRepository,
                        jdbcTrainingSessionRepository
                );

        trainerRepository = jdbcTrainerRepository;
        visitorRepository = jdbcVisitorRepository;
        workoutTypeRepository = jdbcWorkoutTypeRepository;
        sessionRepository = jdbcTrainingSessionRepository;
        enrollmentRepository = jdbcEnrollmentRepository;
    }
}