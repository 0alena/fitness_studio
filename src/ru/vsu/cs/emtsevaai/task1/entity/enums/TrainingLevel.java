package ru.vsu.cs.emtsevaai.task1.entity.enums;

public enum TrainingLevel {
    BEGINNER(1),
    INTERMEDIATE(2),
    ADVANCED(3);

    private final int rank;

    TrainingLevel(int rank) {
        this.rank = rank;
    }

    public int getRank() {
        return rank;
    }
}