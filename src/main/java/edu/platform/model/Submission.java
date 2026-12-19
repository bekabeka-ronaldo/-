package edu.platform.model;

import java.time.LocalDateTime;

/** Студенттің тапсырманы орындауы (жауабы) және оқытушының бағасы. */
public class Submission implements Gradable {
    private int id;
    private final int assignmentId;
    private final int studentId;
    private String studentName;
    private String assignmentTitle;
    private String courseTitle;
    private String answer;
    private LocalDateTime submittedAt;
    private Integer score;       // null - әлі бағаланбаған
    private String feedback;
    private int maxScore;

    public Submission(int id, int assignmentId, int studentId, String answer) {
        this.id = id;
        this.assignmentId = assignmentId;
        this.studentId = studentId;
        this.answer = answer;
    }

    @Override public boolean isGraded() { return score != null; }
    @Override public int getScore() { return score == null ? 0 : score; }
    @Override public int getMaxScore() { return maxScore; }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getAssignmentId() { return assignmentId; }
    public int getStudentId() { return studentId; }
    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
    public String getAssignmentTitle() { return assignmentTitle; }
    public void setAssignmentTitle(String assignmentTitle) { this.assignmentTitle = assignmentTitle; }
    public String getCourseTitle() { return courseTitle; }
    public void setCourseTitle(String courseTitle) { this.courseTitle = courseTitle; }
    public String getAnswer() { return answer; }
    public void setAnswer(String answer) { this.answer = answer; }
    public LocalDateTime getSubmittedAt() { return submittedAt; }
    public void setSubmittedAt(LocalDateTime submittedAt) { this.submittedAt = submittedAt; }
    public Integer getScoreOrNull() { return score; }
    public void setScore(Integer score) { this.score = score; }
    public String getFeedback() { return feedback; }
    public void setFeedback(String feedback) { this.feedback = feedback; }
    public void setMaxScore(int maxScore) { this.maxScore = maxScore; }
}
