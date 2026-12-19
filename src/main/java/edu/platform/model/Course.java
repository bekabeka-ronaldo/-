package edu.platform.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Курс. Сабақтар (Lesson) курстың ішінде өмір сүреді - КОМПОЗИЦИЯ.
 * Курс пен оқытушы арасында - АГРЕГАЦИЯ (teacherId арқылы),
 * студенттермен - АССОЦИАЦИЯ (көпке-көп, enrollments кестесі).
 */
public class Course {
    private int id;
    private String title;
    private String description;
    private int teacherId;
    private String teacherName;
    private LocalDate createdAt;
    private final List<Lesson> lessons = new ArrayList<>();

    public Course(int id, String title, String description, int teacherId) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.teacherId = teacherId;
    }

    public void addLesson(Lesson lesson) { lessons.add(lesson); }
    public List<Lesson> getLessons() { return Collections.unmodifiableList(lessons); }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public int getTeacherId() { return teacherId; }
    public String getTeacherName() { return teacherName; }
    public void setTeacherName(String teacherName) { this.teacherName = teacherName; }
    public LocalDate getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDate createdAt) { this.createdAt = createdAt; }

    @Override public String toString() { return title; }
}
