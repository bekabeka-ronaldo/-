package edu.platform.service;

import edu.platform.dao.*;
import edu.platform.exception.*;
import edu.platform.model.*;
import edu.platform.util.Validator;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/** Тапсырмалар, жауаптар және бағалау логикасы. */
public class AssignmentService {
    private final AssignmentDao assignmentDao;
    private final SubmissionDao submissionDao;
    private final EnrollmentDao enrollmentDao;
    private final CourseDao courseDao;

    public AssignmentService(AssignmentDao a, SubmissionDao s, EnrollmentDao e, CourseDao c) {
        this.assignmentDao = a;
        this.submissionDao = s;
        this.enrollmentDao = e;
        this.courseDao = c;
    }

    public Assignment create(User teacher, Course course, String title, String description,
                             LocalDate deadline, int maxScore) throws EduException {
        if (course.getTeacherId() != teacher.getId())
            throw new ValidationException("Бұл курс сізге тиесілі емес");
        Validator.requireText(title, "Тапсырма атауы");
        if (deadline == null) throw new ValidationException("Мерзімін көрсетіңіз");
        if (maxScore <= 0 || maxScore > 100)
            throw new ValidationException("Максималды балл 1-100 аралығында болуы керек");
        return assignmentDao.save(new Assignment(0, course.getId(), title.trim(), description, deadline, maxScore));
    }

    public void delete(User teacher, Assignment a) throws EduException {
        Course c = courseDao.findById(a.getCourseId()).orElseThrow(() -> new ValidationException("Курс табылмады"));
        if (c.getTeacherId() != teacher.getId())
            throw new ValidationException("Бұл тапсырма сізге тиесілі емес");
        assignmentDao.delete(a.getId());
    }

    public List<Assignment> forStudent(User s) throws DataAccessException { return assignmentDao.findByStudent(s.getId()); }
    public List<Assignment> forTeacher(User t) throws DataAccessException { return assignmentDao.findByTeacher(t.getId()); }

    /** Студент жауап жібереді (қайта жіберсе - жаңартылады). */
    public Submission submit(User student, Assignment a, String answer) throws EduException {
        Validator.requireText(answer, "Жауап");
        if (!enrollmentDao.isEnrolled(student.getId(), a.getCourseId()))
            throw new EnrollmentException("Алдымен курсқа жазылыңыз");
        if (a.isOverdue())
            throw new ValidationException("Тапсыру мерзімі өтіп кеткен (" + a.getDeadline() + ")");
        Optional<Submission> existing = submissionDao.find(a.getId(), student.getId());
        if (existing.isPresent()) {
            Submission s = existing.get();
            if (s.isGraded()) throw new ValidationException("Бағаланған жауапты өзгертуге болмайды");
            s.setAnswer(answer.trim());
            submissionDao.update(s);
            return s;
        }
        return submissionDao.save(new Submission(0, a.getId(), student.getId(), answer.trim()));
    }

    public void grade(User teacher, Submission s, int score, String feedback) throws EduException {
        if (teacher.getRole() != Role.TEACHER)
            throw new ValidationException("Бағалауға тек оқытушы құқылы");
        if (score < 0 || score > s.getMaxScore())
            throw new ValidationException("Балл 0 мен " + s.getMaxScore() + " аралығында болуы керек");
        boolean mine = submissionDao.findByTeacher(teacher.getId()).stream().anyMatch(x -> x.getId() == s.getId());
        if (!mine) throw new ValidationException("Бұл жауап сіздің курсыңызға жатпайды");
        submissionDao.grade(s.getId(), score, feedback);
    }

    public List<Submission> submissionsOfStudent(User s) throws DataAccessException { return submissionDao.findByStudent(s.getId()); }
    public List<Submission> submissionsForTeacher(User t) throws DataAccessException { return submissionDao.findByTeacher(t.getId()); }

    /** Студенттің тапсырма -> жауап картасы (Map). */
    public Map<Integer, Submission> submissionMap(User student) throws DataAccessException {
        return submissionDao.findByStudent(student.getId()).stream()
                .collect(Collectors.toMap(Submission::getAssignmentId, x -> x));
    }

    /** Орташа пайыз (бағаланған жауаптар бойынша). */
    public double averagePercent(List<Submission> list) {
        return list.stream().filter(Submission::isGraded)
                .mapToDouble(Submission::getPercent).average().orElse(0);
    }

    /** Мерзіміне 2 күн қалған және әлі тапсырылмаған тапсырмалар. */
    public List<Assignment> upcomingDeadlines(User student, int days) throws DataAccessException {
        Map<Integer, Submission> done = submissionMap(student);
        LocalDate limit = LocalDate.now().plusDays(days);
        return assignmentDao.findByStudent(student.getId()).stream()
                .filter(a -> !done.containsKey(a.getId()))
                .filter(a -> !a.isOverdue() && !a.getDeadline().isAfter(limit))
                .collect(Collectors.toList());
    }
}
