package ru.vsu.cs.emtsevaai.task1;

import ru.vsu.cs.emtsevaai.task1.entity.Enrollment;
import ru.vsu.cs.emtsevaai.task1.entity.Trainer;
import ru.vsu.cs.emtsevaai.task1.entity.Visitor;
import ru.vsu.cs.emtsevaai.task1.entity.WorkoutType;
import ru.vsu.cs.emtsevaai.task1.service.EnrollmentService;
import ru.vsu.cs.emtsevaai.task1.service.TrainerService;
import ru.vsu.cs.emtsevaai.task1.service.VisitorService;
import ru.vsu.cs.emtsevaai.task1.service.WorkoutTypeService;

import java.util.List;
import java.util.UUID;

public class VisitorConsoleUI {

    private final VisitorService visitorService;
    private final TrainerService trainerService;
    private final WorkoutTypeService workoutTypeService;
    private final EnrollmentService enrollmentService;
    private final ConsoleInput input;

    public VisitorConsoleUI(
            VisitorService visitorService,
            TrainerService trainerService,
            WorkoutTypeService workoutTypeService,
            EnrollmentService enrollmentService,
            ConsoleInput input
    ) {
        this.visitorService = visitorService;
        this.trainerService = trainerService;
        this.workoutTypeService = workoutTypeService;
        this.enrollmentService = enrollmentService;
        this.input = input;
    }

    public void manageVisitors() {
        boolean inMenu = true;

        while (inMenu) {
            System.out.println("\n=== Управление посетителями ===");
            System.out.println("1. Показать всех посетителей");
            System.out.println("2. Добавить посетителя");
            System.out.println("3. Удалить посетителя");
            System.out.println("0. Назад");

            String choice = input.readLine("Выберите действие: ");

            switch (choice) {
                case "1":
                    input.runSafely(this::showVisitors);
                    break;
                case "2":
                    input.runSafely(this::addVisitor);
                    break;
                case "3":
                    input.runSafely(this::deleteVisitor);
                    break;
                case "0":
                    inMenu = false;
                    break;
                default:
                    System.out.println("Неизвестная команда.");
            }
        }
    }

    private void showVisitors() {
        List<Visitor> visitors = visitorService.getAllVisitors();

        if (visitors.isEmpty()) {
            System.out.println("Посетителей пока нет.");
            return;
        }

        System.out.println("\n=== Посетители ===");
        for (Visitor visitor : visitors) {
            System.out.println("Имя: " + visitor.getFullName());
            System.out.println("Телефон: " + visitor.getPhone());
            System.out.println("Уровень: " + visitor.getLevel());
            System.out.println("ID: " + visitor.getId());
            System.out.println("--------------------");
        }
    }

    private void addVisitor() {
        String fullName = input.readLine("Введите имя и фамилию: ");
        String phone = input.readLine("Введите телефон: ");

        Visitor visitor = visitorService.createVisitor(
                fullName,
                phone,
                input.readTrainingLevel()
        );

        System.out.println("Посетитель добавлен.");
        System.out.println("ID посетителя: " + visitor.getId());
    }

    private void deleteVisitor() {
        UUID visitorId = input.readUuid(
                "Введите ID посетителя для удаления (0 — назад): "
        );

        if (visitorId == null) {
            return;
        }

        List<Enrollment> enrollments =
                enrollmentService.getEnrollmentsByVisitor(visitorId);

        if (!enrollments.isEmpty()) {
            System.out.println(
                    "Нельзя удалить посетителя: у него есть записи на занятия."
            );
            return;
        }

        visitorService.deleteVisitor(visitorId);
        System.out.println("Посетитель удалён.");
    }

    public void manageTrainers() {
        boolean inMenu = true;

        while (inMenu) {
            System.out.println("\n=== Управление тренерами ===");
            System.out.println("1. Показать всех тренеров");
            System.out.println("2. Добавить тренера");
            System.out.println("0. Назад");

            String choice = input.readLine("Выберите действие: ");

            switch (choice) {
                case "1":
                    input.runSafely(this::showTrainers);
                    break;
                case "2":
                    input.runSafely(this::addTrainer);
                    break;
                case "0":
                    inMenu = false;
                    break;
                default:
                    System.out.println("Неизвестная команда.");
            }
        }
    }

    private void showTrainers() {
        List<Trainer> trainers = trainerService.getAllTrainers();

        if (trainers.isEmpty()) {
            System.out.println("Тренеров пока нет.");
            return;
        }

        System.out.println("\n=== Тренеры ===");
        for (Trainer trainer : trainers) {
            System.out.println("Имя: " + trainer.getFullName());
            System.out.println("Телефон: " + trainer.getPhone());
            System.out.println("Стаж: "
                    + trainer.getExperienceYears() + " лет");
            System.out.println("ID: " + trainer.getId());
            System.out.println("--------------------");
        }
    }

    private void addTrainer() {
        String fullName = input.readLine("Имя и фамилия тренера: ");
        String phone = input.readLine("Телефон тренера: ");
        int experienceYears = input.readInt("Стаж тренера в годах: ");

        Trainer trainer = trainerService.createTrainer(
                fullName,
                phone,
                experienceYears
        );

        System.out.println("Тренер добавлен. ID: " + trainer.getId());
    }

    public void manageWorkoutTypes() {
        boolean inMenu = true;

        while (inMenu) {
            System.out.println("\n=== Управление видами тренировок ===");
            System.out.println("1. Показать все виды тренировок");
            System.out.println("2. Добавить вид тренировки");
            System.out.println("0. Назад");

            String choice = input.readLine("Выберите действие: ");

            switch (choice) {
                case "1":
                    input.runSafely(this::showWorkoutTypes);
                    break;
                case "2":
                    input.runSafely(this::addWorkoutType);
                    break;
                case "0":
                    inMenu = false;
                    break;
                default:
                    System.out.println("Неизвестная команда.");
            }
        }
    }

    private void showWorkoutTypes() {
        List<WorkoutType> workoutTypes =
                workoutTypeService.getAllWorkoutTypes();

        if (workoutTypes.isEmpty()) {
            System.out.println("Видов тренировок пока нет.");
            return;
        }

        System.out.println("\n=== Виды тренировок ===");
        for (WorkoutType workoutType : workoutTypes) {
            System.out.println("Название: " + workoutType.getName());
            System.out.println("Описание: " + workoutType.getDescription());
            System.out.println("ID: " + workoutType.getId());
            System.out.println("--------------------");
        }
    }

    private void addWorkoutType() {
        String name = input.readLine("Название тренировки: ");
        String description = input.readLine("Описание тренировки: ");

        WorkoutType workoutType = workoutTypeService.createWorkoutType(
                name,
                description
        );

        System.out.println(
                "Вид тренировки добавлен. ID: " + workoutType.getId()
        );
    }
}