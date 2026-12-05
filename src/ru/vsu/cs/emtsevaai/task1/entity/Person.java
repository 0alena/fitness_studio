package ru.vsu.cs.emtsevaai.task1.entity;

import java.util.UUID;

public abstract class Person extends AbstractEntity {

    private String fullName;
    private String phone;

    protected Person(String fullName, String phone) {
        this.fullName = fullName;
        this.phone = phone;
    }

    protected Person(UUID id, String fullName, String phone) {
        super(id);
        this.fullName = fullName;
        this.phone = phone;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }
}