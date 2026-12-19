package edu.platform.service;

import edu.platform.dao.*;

/** Барлық сервистерді бір жерде жинайтын қарапайым контейнер (тәуелділікті енгізу). */
public final class Services {
    public final AuthService auth;
    public final CourseService courses;
    public final AssignmentService assignments;

    public Services() {
        UserDao userDao = new UserDao();
        CourseDao courseDao = new CourseDao();
        LessonDao lessonDao = new LessonDao();
        EnrollmentDao enrollmentDao = new EnrollmentDao();
        AssignmentDao assignmentDao = new AssignmentDao();
        SubmissionDao submissionDao = new SubmissionDao();
        this.auth = new AuthService(userDao);
        this.courses = new CourseService(courseDao, lessonDao, enrollmentDao);
        this.assignments = new AssignmentService(assignmentDao, submissionDao, enrollmentDao, courseDao);
    }
}
