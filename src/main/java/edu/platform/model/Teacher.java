package edu.platform.model;

/** Оқытушы (User класының ұрпағы). */
public class Teacher extends User {
    public Teacher(int id, String fullName, String email, String passwordHash, String department) {
        super(id, fullName, email, passwordHash, department);
    }
    @Override public Role getRole() { return Role.TEACHER; }
    @Override public String getExtraLabel() { return "Кафедра"; }
}
