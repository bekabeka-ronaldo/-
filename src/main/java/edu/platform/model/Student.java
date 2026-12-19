package edu.platform.model;

/** Студент (User класының ұрпағы). */
public class Student extends User {
    public Student(int id, String fullName, String email, String passwordHash, String group) {
        super(id, fullName, email, passwordHash, group);
    }
    @Override public Role getRole() { return Role.STUDENT; }
    @Override public String getExtraLabel() { return "Топ"; }
}
