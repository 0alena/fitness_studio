package ru.vsu.cs.emtsevaai.task1;

import ru.vsu.cs.emtsevaai.task1.entity.Enrollment;
import ru.vsu.cs.emtsevaai.task1.service.EnrollmentService;

import java.util.List;
import java.util.UUID;

public class EnrollmentConsoleUI {

    private final EnrollmentService enrollmentService;
    private final TrainingSessionConsoleUI sessionConsoleUI;
    private final ConsoleInput input;

    public EnrollmentConsoleUI(
            EnrollmentService enrollmentService,
            TrainingSessionConsoleUI sessionConsoleUI,
            ConsoleInput input
    ) {
        this.enrollmentService = enrollmentService;
        this.sessionConsoleUI = sessionConsoleUI;
        this.input = input;
    }

    public void manageEnrollments() {
        boolean inMenu = true;

        while (inMenu) {
            System.out.println("\n=== Записи на занятия ===");
            System.out.println("1. Показать занятия");
            System.out.println("2. Записать посетителя");
            System.out.println("3. Показать все записи");
            System.out.println("4. Показать записи посетителя");
            System.out.println("5. Отменить запись");
            System.out.println("6. Отметить посещение");
            System.out.println("7. Отметить пропуск");
            System.out.println("0. Назад");

            String choice = input.readLine("Выберите действие: ");

            switch (choice) {
                case "1":
                    input.runSafely(sessionConsoleUI::showSessions);
                    break;
                case "2":
                    input.runSafely(this::createEnrollment);
                    break;
                case "3":
                    input.runSafely(this::showEnrollments);
                    break;
                case "4":
                    input.runSafely(this::showEnrollmentsByVisitor);
                    break;
                case "5":
                    input.runSafely(this::cancelEnrollment);
                    break;
                case "6":
                    input.runSafely(this::markAttended);
                    break;
                case "7":
                    input.runSafely(this::markMissed);
                    break;
                case "0":
                    inMenu = false;
                    break;
                default:
                    System.out.println("Неизвестная команда.");
            }
        }
    }

    private void createEnrollment() {
        UUID visitorId = input.readUuid(
                "Введите ID посетителя (0 — назад): "
        );

        if (visitorId == null) {
            return;
        }

        UUID sessionId = input.readUuid(
                "Введите ID занятия (0 — назад): "
        );

        if (sessionId == null) {
            return;
        }

        Enrollment enrollment =
                enrollmentService.createEnrollment(visitorId, sessionId);

        System.out.println("Посетитель записан на занятие.");
        System.out.println("ID записи: " + enrollment.getId());
    }

    private void showEnrollments() {
        List<Enrollment> enrollments =
                enrollmentService.getAllEnrollments();

        if (enrollments.isEmpty()) {
            System.out.println("Записей пока нет.");
            return;
        }

        System.out.println("\n=== Все записи ===");
        for (Enrollment enrollment : enrollments) {
            printEnrollment(enrollment);
        }
    }

    private void showEnrollmentsByVisitor() {
        UUID visitorId = input.readUuid(
                "Введите ID посетителя (0 — назад): "
        );

        if (visitorId == null) {
            return;
        }

        List<Enrollment> enrollments =
                enrollmentService.getEnrollmentsByVisitor(visitorId);

        if (enrollments.isEmpty()) {
            System.out.println("У этого посетителя нет записей.");
            return;
        }

        for (Enrollment enrollment : enrollments) {
            printEnrollment(enrollment);
        }
    }

    private void cancelEnrollment() {
        UUID enrollmentId = input.readUuid(
                "Введите ID записи для отмены (0 — назад): "
        );

        if (enrollmentId == null) {
            return;
        }

        enrollmentService.cancelEnrollment(enrollmentId);
        System.out.println("Запись отменена.");
    }

    private void markAttended() {
        UUID enrollmentId = input.readUuid(
                "Введите ID записи для отметки посещения (0 — назад): "
        );

        if (enrollmentId == null) {
            return;
        }

        enrollmentService.markAttended(enrollmentId);
        System.out.println("Посещение отмечено.");
    }

    private void markMissed() {
        UUID enrollmentId = input.readUuid(
                "Введите ID записи для отметки пропуска (0 — назад): "
        );

        if (enrollmentId == null) {
            return;
        }

        enrollmentService.markMissed(enrollmentId);
        System.out.println("Отмечен пропуск.");
    }

    private void printEnrollment(Enrollment enrollment) {
        System.out.println("\nПосетитель: "
                + enrollment.getVisitor().getFullName());
        System.out.println("Занятие: "
                + enrollment.getSession()
                .getWorkoutType()
                .getName());
        System.out.println("Дата и время: "
                + input.formatDateTime(
                enrollment.getSession().getStartsAt()
        ));
        System.out.println("Время окончания: "
                + input.formatDateTime(
                enrollment.getSession().getEndsAt()
        ));
        System.out.println("Статус записи: " + enrollment.getStatus());
        System.out.println("ID записи: " + enrollment.getId());
        System.out.println("--------------------");
    }
}