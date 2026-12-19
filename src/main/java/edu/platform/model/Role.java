package edu.platform.model;

/** Пайдаланушы рөлі. */
public enum Role {
    STUDENT("Студент"), TEACHER("Оқытушы");

    private final String title;
    Role(String title) { this.title = title; }
    public String getTitle() { return title; }
}
