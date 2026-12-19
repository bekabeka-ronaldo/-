package edu.platform.service;

import edu.platform.dao.*;
import edu.platform.exception.*;
import edu.platform.model.*;
import edu.platform.util.Validator;
import java.util.List;

/** Курстар, сабақтар және жазылу логикасы. */
public class CourseService {
    private final CourseDao courseDao;
    private final LessonDao lessonDao;
    private final EnrollmentDao enrollmentDao;

    public CourseService(CourseDao courseDao, LessonDao lessonDao, EnrollmentDao enrollmentDao) {
        this.courseDao = courseDao;
        this.lessonDao = lessonDao;
        this.enrollmentDao = enrollmentDao;
    }

    public Course createCourse(User teacher, String title, String description) throws EduException {
        requireTeacher(teacher);
        Validator.requireText(title, "Курс атауы");
        return courseDao.save(new Course(0, title.trim(), description == null ? "" : description.trim(), teacher.getId()));
    }

    public void updateCourse(User teacher, Course course, String title, String description) throws EduException {
        requireOwner(teacher, course);
        Validator.requireText(title, "Курс атауы");
        course.setTitle(title.trim());
        course.setDescription(description);
        courseDao.update(course);
    }

    public void deleteCourse(User teacher, Course course) throws EduException {
        requireOwner(teacher, course);
        courseDao.delete(course.getId());
    }

    public List<Course> allCourses() throws DataAccessException { return courseDao.findAll(); }
    public List<Course> coursesOfTeacher(User t) throws DataAccessException { return courseDao.findByTeacher(t.getId()); }
    public List<Course> coursesOfStudent(User s) throws DataAccessException { return courseDao.findByStudent(s.getId()); }
    public int studentCount(Course c) throws DataAccessException { return courseDao.countStudents(c.getId()); }
    public List<User> studentsOf(Course c) throws DataAccessException { return enrollmentDao.findStudentsByCourse(c.getId()); }

    /** Курстың сабақтарын жүктеп, Course объектісінің ішіне салады (композиция). */
    public Course loadWithLessons(Course course) throws DataAccessException {
        for (Lesson l : lessonDao.findByCourse(course.getId())) course.addLesson(l);
        return course;
    }

    public List<Lesson> lessons(Course course) throws DataAccessException { return lessonDao.findByCourse(course.getId()); }

    public Lesson addLesson(User teacher, Course course, String title, String content) throws EduException {
        requireOwner(teacher, course);
        Validator.requireText(title, "Сабақ тақырыбы");
        return lessonDao.save(new Lesson(0, course.getId(), title.trim(), content));
    }

    public void deleteLesson(User teacher, Course course, Lesson lesson) throws EduException {
        requireOwner(teacher, course);
        lessonDao.delete(lesson.getId());
    }

    public void enroll(User student, Course course) throws EduException {
        if (student.getRole() != Role.STUDENT)
            throw new EnrollmentException("Курсқа тек студенттер жазыла алады");
        if (enrollmentDao.isEnrolled(student.getId(), course.getId()))
            throw new EnrollmentException("Сіз бұл курсқа бұрын жазылғансыз");
        enrollmentDao.enroll(student.getId(), course.getId());
    }

    public void unenroll(User student, Course course) throws EduException {
        if (!enrollmentDao.unenroll(student.getId(), course.getId()))
            throw new EnrollmentException("Сіз бұл курсқа жазылмағансыз");
    }

    private void requireTeacher(User u) throws EduException {
        if (u == null || u.getRole() != Role.TEACHER)
            throw new ValidationException("Бұл әрекет тек оқытушыға рұқсат етілген");
    }

    private void requireOwner(User teacher, Course course) throws EduException {
        requireTeacher(teacher);
        if (course.getTeacherId() != teacher.getId())
            throw new ValidationException("Бұл курс сізге тиесілі емес");
    }
}
