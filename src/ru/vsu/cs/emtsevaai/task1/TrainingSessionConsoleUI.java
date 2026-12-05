package ru.vsu.cs.emtsevaai.task1;

import ru.vsu.cs.emtsevaai.task1.entity.Enrollment;
import ru.vsu.cs.emtsevaai.task1.entity.Trainer;
import ru.vsu.cs.emtsevaai.task1.entity.TrainingSession;
import ru.vsu.cs.emtsevaai.task1.entity.WorkoutType;
import ru.vsu.cs.emtsevaai.task1.entity.enums.EnrollmentStatus;
import ru.vsu.cs.emtsevaai.task1.service.EnrollmentService;
import ru.vsu.cs.emtsevaai.task1.service.TrainerService;
import ru.vsu.cs.emtsevaai.task1.service.TrainingSessionService;
import ru.vsu.cs.emtsevaai.task1.service.WorkoutTypeService;
import ru.vsu.cs.emtsevaai.task1.service.dto.CreateTrainingSessionRequest;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class TrainingSessionConsoleUI {

    private final TrainingSessionService sessionService;
    private final EnrollmentService enrollmentService;
    private final TrainerService trainerService;
    private final WorkoutTypeService workoutTypeService;
    private final ConsoleInput input;

    public TrainingSessionConsoleUI(
            TrainingSessionService sessionService,
            EnrollmentService enrollmentService,
            TrainerService trainerService,
            WorkoutTypeService workoutTypeService,
            ConsoleInput input
    ) {
        this.sessionService = sessionService;
        this.enrollmentService = enrollmentService;
        this.trainerService = trainerService;
        this.workoutTypeService = workoutTypeService;
        this.input = input;
    }

    public void manageSessions() {
        boolean inMenu = true;

        while (inMenu) {
            System.out.println("\n=== Управление занятиями ===");
            System.out.println("1. Показать все занятия");
            System.out.println("2. Создать занятие");
            System.out.println("3. Завершить занятие");
            System.out.println("4. Удалить занятие");
            System.out.println("0. Назад");

            String choice = input.readLine("Выберите действие: ");

            switch (choice) {
                case "1":
                    input.runSafely(this::showSessions);
                    break;
                case "2":
                    input.runSafely(this::addSession);
                    break;
                case "3":
                    input.runSafely(this::completeSession);
                    break;
                case "4":
                    input.runSafely(this::deleteSession);
                    break;
                case "0":
                    inMenu = false;
                    break;
                default:
                    System.out.println("Неизвестная команда.");
            }
        }
    }

    public void showSessions() {
        List<TrainingSession> sessions = sessionService.getAllSessions();

        if (sessions.isEmpty()) {
            System.out.println("Занятий пока нет.");
            return;
        }

        System.out.println("\n=== Занятия ===");
        for (TrainingSession session : sessions) {
            printSession(session);
        }
    }

    private void addSession() {
        Trainer trainer = selectTrainer();
        if (trainer == null) {
            return;
        }

        WorkoutType workoutType = selectWorkoutType();
        if (workoutType == null) {
            return;
        }

        LocalDateTime startsAt = input.readDateTime("Начало занятия");
        LocalDateTime endsAt = input.readDateTime("Окончание занятия");

        CreateTrainingSessionRequest request =
                new CreateTrainingSessionRequest(
                        trainer,
                        workoutType,
                        startsAt,
                        endsAt,
                        input.readTrainingLevel(),
                        input.readInt("Количество мест: ")
                );

        TrainingSession session = sessionService.createSession(request);

        System.out.println("Занятие создано.");
        System.out.println("ID занятия: " + session.getId());
    }

    private void completeSession() {
        UUID sessionId = input.readUuid(
                "Введите ID занятия для завершения (0 — назад): "
        );

        if (sessionId == null) {
            return;
        }

        sessionService.completeSession(sessionId);
        System.out.println("Занятие завершено.");
    }

    private void deleteSession() {
        UUID sessionId = input.readUuid(
                "Введите ID занятия для удаления (0 — назад): "
        );

        if (sessionId == null) {
            return;
        }

        sessionService.deleteSession(sessionId);
        System.out.println("Занятие удалено.");
    }

    private void printSession(TrainingSession session) {
        long bookedCount = enrollmentService.getAllEnrollments()
                .stream()
                .filter(enrollment ->
                        enrollment.getSession() != null
                                && enrollment.getSession().getId()
                                .equals(session.getId())
                )
                .filter(enrollment ->
                        enrollment.getStatus() == EnrollmentStatus.BOOKED
                )
                .count();

        System.out.println("\nТренировка: "
                + session.getWorkoutType().getName());
        System.out.println("Тренер: "
                + session.getTrainer().getFullName());
        System.out.println("Время: "
                + input.formatDateTime(session.getStartsAt())
                + " — "
                + input.formatDateTime(session.getEndsAt()));
        System.out.println("Нужный уровень: "
                + session.getRequiredLevel());
        System.out.println("Записано мест: "
                + bookedCount + " из " + session.getCapacity());
        System.out.println("Статус занятия: " + session.getStatus());
        System.out.println("ID занятия: " + session.getId());
        System.out.println("--------------------");
    }

    private Trainer selectTrainer() {
        List<Trainer> trainers = trainerService.getAllTrainers();

        if (trainers.isEmpty()) {
            System.out.println(
                    "Сначала добавьте тренера в разделе "
                            + "«Управление тренерами»."
            );
            return null;
        }

        System.out.println("\nВыберите тренера (0 — отмена):");
        for (int i = 0; i < trainers.size(); i++) {
            Trainer trainer = trainers.get(i);
            System.out.printf(
                    "%d. %s, стаж %d лет%n",
                    i + 1,
                    trainer.getFullName(),
                    trainer.getExperienceYears()
            );
        }

        int selection = input.readInt("Ваш выбор: ");

        if (selection == 0) {
            return null;
        }

        if (selection < 1 || selection > trainers.size()) {
            throw new IllegalArgumentException(
                    "Нет тренера с таким номером"
            );
        }

        return trainers.get(selection - 1);
    }

    private WorkoutType selectWorkoutType() {
        List<WorkoutType> workoutTypes =
                workoutTypeService.getAllWorkoutTypes();

        if (workoutTypes.isEmpty()) {
            System.out.println(
                    "Сначала добавьте вид тренировки "
                            + "в соответствующем разделе."
            );
            return null;
        }

        System.out.println("\nВыберите вид тренировки (0 — отмена):");
        for (int i = 0; i < workoutTypes.size(); i++) {
            System.out.printf(
                    "%d. %s%n",
                    i + 1,
                    workoutTypes.get(i).getName()
            );
        }

        int selection = input.readInt("Ваш выбор: ");

        if (selection == 0) {
            return null;
        }

        if (selection < 1 || selection > workoutTypes.size()) {
            throw new IllegalArgumentException(
                    "Нет вида тренировки с таким номером"
            );
        }

        return workoutTypes.get(selection - 1);
    }
}