package ru.vsu.cs.emtsevaai.task1.entity;

import java.util.UUID;

public class WorkoutType extends AbstractEntity {

    private String name;
    private String description;

    public WorkoutType(String name, String description) {
        this.name = name;
        this.description = description;
    }

    public WorkoutType(UUID id, String name, String description) {
        super(id);
        this.name = name;
        this.description = description;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}