package ru.vsu.cs.emtsevaai.task1.factory;

import ru.vsu.cs.emtsevaai.task1.ConsoleUI;

public final class FitnessStudioFactory {

    private FitnessStudioFactory() {
    }

    public static ConsoleUI createConsoleUI() {
        FitnessStudioRepositories repositories =
                new FitnessStudioRepositories();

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