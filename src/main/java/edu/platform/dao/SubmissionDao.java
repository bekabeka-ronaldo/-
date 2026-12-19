package edu.platform.dao;

import edu.platform.exception.DataAccessException;
import edu.platform.model.Submission;
import edu.platform.util.DatabaseManager;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SubmissionDao implements Repository<Submission> {
    private final DatabaseManager db = DatabaseManager.getInstance();

    private static final String SELECT =
            "SELECT s.*, u.full_name AS student_name, a.title AS assignment_title, a.max_score, c.title AS course_title " +
            "FROM submissions s JOIN users u ON u.id=s.student_id " +
            "JOIN assignments a ON a.id=s.assignment_id JOIN courses c ON c.id=a.course_id ";

    private Submission map(ResultSet rs) throws SQLException {
        Submission s = new Submission(rs.getInt("id"), rs.getInt("assignment_id"),
                rs.getInt("student_id"), rs.getString("answer"));
        s.setStudentName(rs.getString("student_name"));
        s.setAssignmentTitle(rs.getString("assignment_title"));
        s.setCourseTitle(rs.getString("course_title"));
        s.setMaxScore(rs.getInt("max_score"));
        s.setFeedback(rs.getString("feedback"));
        int score = rs.getInt("score");
        s.setScore(rs.wasNull() ? null : score);
        Timestamp t = rs.getTimestamp("submitted_at");
        if (t != null) s.setSubmittedAt(t.toLocalDateTime());
        return s;
    }

    private List<Submission> query(String sql, Integer p) throws DataAccessException {
        List<Submission> list = new ArrayList<>();
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            if (p != null) ps.setInt(1, p);
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) list.add(map(rs)); }
            return list;
        } catch (SQLException e) {
            throw new DataAccessException("Жауаптарды оқу қатесі: " + e.getMessage(), e);
        }
    }

    @Override
    public Submission save(Submission s) throws DataAccessException {
        String sql = "INSERT INTO submissions(assignment_id,student_id,answer) VALUES(?,?,?)";
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, new String[]{"id"})) {
            ps.setInt(1, s.getAssignmentId());
            ps.setInt(2, s.getStudentId());
            ps.setString(3, s.getAnswer());
            ps.executeUpdate();
            try (ResultSet k = ps.getGeneratedKeys()) { if (k.next()) s.setId(k.getInt(1)); }
            return s;
        } catch (SQLException e) {
            throw new DataAccessException("Жауапты сақтау қатесі: " + e.getMessage(), e);
        }
    }

    @Override public Optional<Submission> findById(int id) throws DataAccessException {
        List<Submission> l = query(SELECT + "WHERE s.id=?", id);
        return l.isEmpty() ? Optional.empty() : Optional.of(l.get(0));
    }

    @Override public List<Submission> findAll() throws DataAccessException {
        return query(SELECT + "ORDER BY s.submitted_at DESC", null);
    }

    public Optional<Submission> find(int assignmentId, int studentId) throws DataAccessException {
        String sql = SELECT + "WHERE s.assignment_id=? AND s.student_id=?";
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, assignmentId);
            ps.setInt(2, studentId);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? Optional.of(map(rs)) : Optional.empty(); }
        } catch (SQLException e) {
            throw new DataAccessException("Жауапты оқу қатесі: " + e.getMessage(), e);
        }
    }

    public List<Submission> findByStudent(int studentId) throws DataAccessException {
        return query(SELECT + "WHERE s.student_id=? ORDER BY s.submitted_at DESC", studentId);
    }

    public List<Submission> findByTeacher(int teacherId) throws DataAccessException {
        return query(SELECT + "WHERE c.teacher_id=? ORDER BY s.submitted_at DESC", teacherId);
    }

    /** Студент жауабын өзгерту (бағаланбаған болса, бағаны тастайды). */
    @Override
    public boolean update(Submission s) throws DataAccessException {
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "UPDATE submissions SET answer=?, submitted_at=CURRENT_TIMESTAMP WHERE id=?")) {
            ps.setString(1, s.getAnswer());
            ps.setInt(2, s.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Жауапты жаңарту қатесі: " + e.getMessage(), e);
        }
    }

    public boolean grade(int submissionId, int score, String feedback) throws DataAccessException {
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement("UPDATE submissions SET score=?, feedback=? WHERE id=?")) {
            ps.setInt(1, score);
            ps.setString(2, feedback);
            ps.setInt(3, submissionId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Бағалау қатесі: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean delete(int id) throws DataAccessException {
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM submissions WHERE id=?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Жауапты жою қатесі: " + e.getMessage(), e);
        }
    }
}
