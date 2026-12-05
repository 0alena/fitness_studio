package ru.vsu.cs.emtsevaai.task1;

import ru.vsu.cs.emtsevaai.task1.service.EnrollmentService;
import ru.vsu.cs.emtsevaai.task1.service.TrainerService;
import ru.vsu.cs.emtsevaai.task1.service.TrainingSessionService;
import ru.vsu.cs.emtsevaai.task1.service.VisitorService;
import ru.vsu.cs.emtsevaai.task1.service.WorkoutTypeService;

public class ConsoleUI {

    private final VisitorConsoleUI visitorConsoleUI;
    private final TrainingSessionConsoleUI sessionConsoleUI;
    private final EnrollmentConsoleUI enrollmentConsoleUI;
    private final ConsoleInput input;

    public ConsoleUI(
            VisitorService visitorService,
            TrainerService trainerService,
            WorkoutTypeService workoutTypeService,
            TrainingSessionService sessionService,
            EnrollmentService enrollmentService
    ) {
        input = new ConsoleInput();

        visitorConsoleUI = new VisitorConsoleUI(
                visitorService,
                trainerService,
                workoutTypeService,
                enrollmentService,
                input
        );

        sessionConsoleUI = new TrainingSessionConsoleUI(
                sessionService,
                enrollmentService,
                trainerService,
                workoutTypeService,
                input
        );

        enrollmentConsoleUI = new EnrollmentConsoleUI(
                enrollmentService,
                sessionConsoleUI,
                input
        );
    }

    public void start() {
        boolean running = true;

        while (running) {
            printMainMenu();
            String choice = input.readLine("Выберите действие: ");

            switch (choice) {
                case "1":
                    visitorConsoleUI.manageVisitors();
                    break;
                case "2":
                    sessionConsoleUI.manageSessions();
                    break;
                case "3":
                    enrollmentConsoleUI.manageEnrollments();
                    break;
                case "4":
                    visitorConsoleUI.manageTrainers();
                    break;
                case "5":
                    visitorConsoleUI.manageWorkoutTypes();
                    break;
                case "0":
                    running = false;
                    System.out.println("Программа завершена.");
                    break;
                default:
                    System.out.println(
                            "Неизвестная команда. Попробуйте ещё раз."
                    );
            }
        }
    }

    private void printMainMenu() {
        System.out.println("\n=== Система управления фитнес-студией ===");
        System.out.println("1. Управление посетителями");
        System.out.println("2. Управление занятиями");
        System.out.println("3. Записи на занятия");
        System.out.println("4. Управление тренерами");
        System.out.println("5. Управление видами тренировок");
        System.out.println("0. Выход");
    }
}