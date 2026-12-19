package edu.platform;

import edu.platform.exception.*;
import edu.platform.model.*;
import edu.platform.service.Services;
import edu.platform.util.DatabaseManager;
import edu.platform.util.PasswordUtil;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.Callable;

/**
 * Қосымшаның бизнес-логикасы мен дерекқормен байланысын тексеретін өзіндік тест.
 * Іске қосу: java -cp target/classes:target/test-classes:postgresql.jar edu.platform.AppSelfTest
 * Тест бөлек eduplatform_test дерекқорында жүреді (негізгі деректерге тиіспейді).
 */
public class AppSelfTest {
    static int passed = 0, failed = 0;

    static void check(String name, Callable<Boolean> test) {
        try {
            if (test.call()) { passed++; System.out.println("[OK]   " + name); }
            else { failed++; System.out.println("[FAIL] " + name); }
        } catch (Exception e) {
            failed++; System.out.println("[FAIL] " + name + " -> " + e);
        }
    }

    static boolean throwsEx(Class<? extends Exception> type, ThrowingRunnable r) {
        try { r.run(); return false; }
        catch (Exception e) { return type.isInstance(e); }
    }

    interface ThrowingRunnable { void run() throws Exception; }

    public static void main(String[] args) throws Exception {
        System.setProperty("edu.db.url", System.getProperty("edu.db.url", "jdbc:postgresql://localhost:5432/eduplatform_test"));
        DatabaseManager.getInstance().init();
        try (java.sql.Connection c = DatabaseManager.getInstance().getConnection(); java.sql.Statement st = c.createStatement()) {
            st.execute("TRUNCATE submissions, assignments, enrollments, lessons, courses, users RESTART IDENTITY CASCADE");
        }
        Services s = new Services();

        // --- 1. Тіркелу / кіру ---
        User teacher = s.auth.register("Тест Оқытушы", "t@test.kz", "secret1", Role.TEACHER, "ИТ кафедрасы");
        User student = s.auth.register("Тест Студент", "s@test.kz", "secret2", Role.STUDENT, "ИС-31");
        check("T01 Оқытушы тіркелді, id берілді", () -> teacher.getId() > 0 && teacher instanceof Teacher);
        check("T02 Студент Student класы ретінде жасалды (Factory)", () -> student instanceof Student);
        check("T03 Дұрыс логин/құпиясөзбен кіру", () -> s.auth.login("s@test.kz", "secret2").getId() == student.getId());
        check("T04 Қате құпиясөз -> AuthenticationException", () -> throwsEx(AuthenticationException.class, () -> s.auth.login("s@test.kz", "wrong")));
        check("T05 Бар емес email -> AuthenticationException", () -> throwsEx(AuthenticationException.class, () -> s.auth.login("no@test.kz", "secret2")));
        check("T06 Қайталанатын email -> ValidationException", () -> throwsEx(ValidationException.class, () -> s.auth.register("X", "s@test.kz", "secret2", Role.STUDENT, "A")));
        check("T07 Қате email пішімі -> ValidationException", () -> throwsEx(ValidationException.class, () -> s.auth.register("X", "bad-email", "secret2", Role.STUDENT, "A")));
        check("T08 Қысқа құпиясөз -> ValidationException", () -> throwsEx(ValidationException.class, () -> s.auth.register("X", "x@test.kz", "123", Role.STUDENT, "A")));
        check("T09 Құпиясөз хэштелген (ашық мәтін емес)", () -> !student.getPasswordHash().contains("secret2") && PasswordUtil.verify("secret2", student.getPasswordHash()));

        // --- 2. Курстар CRUD ---
        Course course = s.courses.createCourse(teacher, "Тест курсы", "Сипаттама");
        check("T10 Курс жасалды (Create)", () -> course.getId() > 0);
        check("T11 Курс тізімде бар (Read)", () -> s.courses.coursesOfTeacher(teacher).size() == 1);
        check("T12 Курс атауы жаңартылды (Update)", () -> {
            s.courses.updateCourse(teacher, course, "Жаңа атау", "Жаңа сипаттама");
            return s.courses.allCourses().get(0).getTitle().equals("Жаңа атау");
        });
        check("T13 Бос атаумен курс -> ValidationException", () -> throwsEx(ValidationException.class, () -> s.courses.createCourse(teacher, "  ", "x")));
        check("T14 Студент курс жасай алмайды", () -> throwsEx(ValidationException.class, () -> s.courses.createCourse(student, "A", "B")));

        // --- 3. Сабақтар (композиция) ---
        s.courses.addLesson(teacher, course, "1-сабақ", "Мазмұн");
        s.courses.addLesson(teacher, course, "2-сабақ", "Мазмұн");
        check("T15 Сабақтар Course ішіне жүктелді (композиция)", () -> s.courses.loadWithLessons(course).getLessons().size() == 2);

        // --- 4. Жазылу ---
        check("T16 Студент курсқа жазылды", () -> { s.courses.enroll(student, course); return s.courses.coursesOfStudent(student).size() == 1; });
        check("T17 Қайта жазылу -> EnrollmentException", () -> throwsEx(EnrollmentException.class, () -> s.courses.enroll(student, course)));
        check("T18 Оқытушы курсқа жазыла алмайды", () -> throwsEx(EnrollmentException.class, () -> s.courses.enroll(teacher, course)));
        check("T19 Курстағы студенттер саны = 1", () -> s.courses.studentCount(course) == 1 && s.courses.studentsOf(course).get(0).getId() == student.getId());

        // --- 5. Тапсырмалар мен бағалау ---
        Assignment a = s.assignments.create(teacher, course, "ЛР1", "Сипаттама", LocalDate.now().plusDays(5), 100);
        Assignment late = s.assignments.create(teacher, course, "Ескі", "-", LocalDate.now().minusDays(1), 10);
        check("T20 Тапсырма жасалды", () -> a.getId() > 0 && s.assignments.forStudent(student).size() == 2);
        check("T21 Қате максималды балл -> ValidationException", () -> throwsEx(ValidationException.class, () -> s.assignments.create(teacher, course, "X", "", LocalDate.now(), 0)));
        check("T22 Студент жауап жіберді", () -> s.assignments.submit(student, a, "Менің жауабым").getId() > 0);
        check("T23 Жауапты қайта жіберу жаңартады (дубликат жоқ)", () -> { s.assignments.submit(student, a, "Түзетілген"); return s.assignments.submissionsOfStudent(student).size() == 1; });
        check("T24 Мерзімі өткен тапсырма қабылданбайды", () -> throwsEx(ValidationException.class, () -> s.assignments.submit(student, late, "кеш")));
        check("T25 Бос жауап -> ValidationException", () -> throwsEx(ValidationException.class, () -> s.assignments.submit(student, a, "")));
        Submission sub = s.assignments.submissionsForTeacher(teacher).get(0);
        check("T26 Оқытушы 85 балл қойды", () -> { s.assignments.grade(teacher, sub, 85, "Жақсы"); return s.assignments.submissionsOfStudent(student).get(0).getScore() == 85; });
        check("T27 Максимумнан жоғары балл -> ValidationException", () -> throwsEx(ValidationException.class, () -> s.assignments.grade(teacher, sub, 101, "")));
        check("T28 Студент баға қоя алмайды", () -> throwsEx(ValidationException.class, () -> s.assignments.grade(student, sub, 50, "")));
        check("T29 Бағаланған жауапты өзгерту мүмкін емес", () -> throwsEx(ValidationException.class, () -> s.assignments.submit(student, a, "қайта")));
        check("T30 Баға шкаласы: 85% -> B және 4 (Strategy)", () -> {
            Submission g = s.assignments.submissionsOfStudent(student).get(0);
            return new PercentGradingStrategy().convert(g).equals("B") && new FivePointGradingStrategy().convert(g).startsWith("4");
        });
        check("T31 Орташа пайыз = 85", () -> Math.abs(s.assignments.averagePercent(s.assignments.submissionsOfStudent(student)) - 85) < 0.01);
        check("T32 Жақындап келе жатқан мерзімдер (7 күндік терезе)", () -> s.assignments.upcomingDeadlines(student, 7).isEmpty()); // ЛР1 тапсырылған

        // --- 6. Жою (каскад) ---
        check("T33 Тапсырма жойылды (Delete)", () -> { s.assignments.delete(teacher, late); return s.assignments.forTeacher(teacher).size() == 1; });
        check("T34 Курсты жою сабақтар мен жазылуларды да жояды (CASCADE)", () -> {
            s.courses.deleteCourse(teacher, course);
            return s.courses.allCourses().isEmpty() && s.assignments.forStudent(student).isEmpty()
                    && s.assignments.submissionsOfStudent(student).isEmpty();
        });

        System.out.println("\nНәтиже: " + passed + " сәтті, " + failed + " сәтсіз, барлығы " + (passed + failed));
        System.exit(failed == 0 ? 0 : 1);
    }
}
