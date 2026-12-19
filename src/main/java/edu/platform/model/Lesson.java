package edu.platform.model;

/** Курс сабағы (Course құрамдас бөлігі). */
public class Lesson {
    private int id;
    private final int courseId;
    private String title;
    private String content;

    public Lesson(int id, int courseId, String title, String content) {
        this.id = id;
        this.courseId = courseId;
        this.title = title;
        this.content = content;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getCourseId() { return courseId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    @Override public String toString() { return title; }
}
