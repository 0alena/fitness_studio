package ru.vsu.cs.emtsevaai.task1;

import ru.vsu.cs.emtsevaai.task1.entity.enums.TrainingLevel;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;
import java.util.UUID;

public class ConsoleInput {

    private final Scanner scanner = new Scanner(System.in);

    private final DateTimeFormatter dateTimeFormatter =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    public int readInt(String prompt) {
        while (true) {
            String input = readLine(prompt);

            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException exception) {
                System.out.println("Введите целое число.");
            }
        }
    }

    public UUID readUuid(String prompt) {
        while (true) {
            String input = readLine(prompt);

            if (input.equals("0")) {
                System.out.println("Действие отменено.");
                return null;
            }

            try {
                return UUID.fromString(input);
            } catch (IllegalArgumentException exception) {
                System.out.println(
                        "Неверный ID. Скопируйте полный ID из списка "
                                + "или введите 0 для возврата."
                );
            }
        }
    }

    public TrainingLevel readTrainingLevel() {
        while (true) {
            System.out.println("Выберите уровень подготовки:");
            System.out.println("1. BEGINNER — начальный");
            System.out.println("2. INTERMEDIATE — средний");
            System.out.println("3. ADVANCED — продвинутый");

            String choice = readLine("Ваш выбор: ");

            switch (choice) {
                case "1":
                    return TrainingLevel.BEGINNER;
                case "2":
                    return TrainingLevel.INTERMEDIATE;
                case "3":
                    return TrainingLevel.ADVANCED;
                default:
                    System.out.println("Введите 1, 2 или 3.");
            }
        }
    }

    public LocalDateTime readDateTime(String prompt) {
        while (true) {
            String input = readLine(
                    prompt + " (например, 2026-12-01 18:30): "
            );

            try {
                return LocalDateTime.parse(input, dateTimeFormatter);
            } catch (DateTimeParseException exception) {
                System.out.println(
                        "Неверный формат. Пример: 2026-12-01 18:30"
                );
            }
        }
    }

    public String formatDateTime(LocalDateTime dateTime) {
        return dateTime.format(dateTimeFormatter);
    }

    public void runSafely(Runnable action) {
        try {
            action.run();
        } catch (RuntimeException exception) {
            System.out.println("Ошибка: " + exception.getMessage());
        }
    }
}