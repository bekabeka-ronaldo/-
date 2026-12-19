package edu.platform.util;

import edu.platform.dao.UserDao;
import edu.platform.model.*;
import edu.platform.service.Services;
import java.time.LocalDate;

/** Бастапқы демо-деректер (дерекқор бос болса ғана толтырылады). */
public final class DemoData {
    private DemoData() {}

    public static void seedIfEmpty(Services s) throws Exception {
        if (!new UserDao().findAll().isEmpty()) return;

        User t1 = s.auth.register("Айгүл Нұрланқызы", "aigul@edu.kz", "teacher123", Role.TEACHER, "Информатика кафедрасы");
        User t2 = s.auth.register("Ерлан Сапарұлы", "erlan@edu.kz", "teacher123", Role.TEACHER, "Математика кафедрасы");
        User st1 = s.auth.register("Дана Әлиева", "dana@edu.kz", "student123", Role.STUDENT, "ИС-31");
        User st2 = s.auth.register("Арман Қасымов", "arman@edu.kz", "student123", Role.STUDENT, "ИС-31");
        s.auth.register("Мадина Серікова", "madina@edu.kz", "student123", Role.STUDENT, "ИС-32");

        Course java = s.courses.createCourse(t1, "Java-да ООП", "Объектіге бағытталған бағдарламалаудың негіздері: класс, мұрагерлік, полиморфизм.");
        Course sql = s.courses.createCourse(t1, "Деректер қоры және SQL", "Реляциялық дерекқорлар, SQL сұраныстары, JDBC.");
        Course math = s.courses.createCourse(t2, "Дискретті математика", "Жиындар, графтар, комбинаторика.");

        s.courses.addLesson(t1, java, "1-сабақ. Класс және объект", "Класс - объектінің сипаттамасы. Объект - класстың данасы.");
        s.courses.addLesson(t1, java, "2-сабақ. Мұрагерлік", "extends кілт сөзі арқылы класты мұралау.");
        s.courses.addLesson(t1, java, "3-сабақ. Полиморфизм", "Әдісті қайта анықтау (override) және интерфейстер.");
        s.courses.addLesson(t1, sql, "1-сабақ. SELECT сұранысы", "SELECT, WHERE, ORDER BY, JOIN.");
        s.courses.addLesson(t2, math, "1-сабақ. Жиындар", "Жиын ұғымы, амалдар, Эйлер-Венн диаграммалары.");

        s.assignments.create(t1, java, "Лабораториялық жұмыс №1", "Student және Teacher кластарын құрыңыз.", LocalDate.now().plusDays(7), 100);
        s.assignments.create(t1, java, "Лабораториялық жұмыс №2", "Интерфейс пен абстрактілі класты қолданыңыз.", LocalDate.now().plusDays(1), 50);
        s.assignments.create(t1, sql, "SQL тапсырмасы", "Үш кестеден JOIN сұранысын жазыңыз.", LocalDate.now().plusDays(10), 30);

        s.courses.enroll(st1, java);
        s.courses.enroll(st1, sql);
        s.courses.enroll(st2, java);
    }
}
