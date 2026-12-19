package edu.platform.model;

/** Бағаланатын объектілерге арналған интерфейс. */
public interface Gradable {
    boolean isGraded();
    int getScore();
    int getMaxScore();

    /** default-әдіс: пайыздық көрсеткіш. */
    default double getPercent() {
        return getMaxScore() == 0 ? 0 : getScore() * 100.0 / getMaxScore();
    }
}
