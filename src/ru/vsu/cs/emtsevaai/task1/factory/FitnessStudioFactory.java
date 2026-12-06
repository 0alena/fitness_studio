package ru.vsu.cs.emtsevaai.task1.factory;

import ru.vsu.cs.emtsevaai.task1.ConsoleUI;

import javax.sql.DataSource;

public final class FitnessStudioFactory {

    private FitnessStudioFactory() {
    }

    public static ConsoleUI createConsoleUI(DataSource dataSource) {
        FitnessStudioRepositories repositories =
                new FitnessStudioRepositories(dataSource);

        FitnessStudioServices services =
                new FitnessStudioServices(repositories);

        return new ConsoleUI(
                services.visitorService,
                services.trainerService,
                services.workoutTypeService,
                services.sessionService,
                services.enrollmentService
        );
    }
}