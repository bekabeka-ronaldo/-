package edu.platform.model;

import java.time.LocalDate;

/** Тапсырма: курсқа тиесілі, мерзімі мен максималды балы бар. */
public class Assignment {
    private int id;
    private final int courseId;
    private String courseTitle;
    private String title;
    private String description;
    private LocalDate deadline;
    private int maxScore;

    public Assignment(int id, int courseId, String title, String description, LocalDate deadline, int maxScore) {
        this.id = id;
        this.courseId = courseId;
        this.title = title;
        this.description = description;
        this.deadline = deadline;
        this.maxScore = maxScore;
    }

    public boolean isOverdue() { return LocalDate.now().isAfter(deadline); }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getCourseId() { return courseId; }
    public String getCourseTitle() { return courseTitle; }
    public void setCourseTitle(String courseTitle) { this.courseTitle = courseTitle; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public LocalDate getDeadline() { return deadline; }
    public void setDeadline(LocalDate deadline) { this.deadline = deadline; }
    public int getMaxScore() { return maxScore; }
    public void setMaxScore(int maxScore) { this.maxScore = maxScore; }

    @Override public String toString() { return title; }
}
