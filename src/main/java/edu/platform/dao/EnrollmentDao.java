package edu.platform.dao;

import edu.platform.exception.DataAccessException;
import edu.platform.model.Role;
import edu.platform.model.User;
import edu.platform.util.DatabaseManager;
import edu.platform.util.UserFactory;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Студент пен курс арасындағы көпке-көп байланыс. */
public class EnrollmentDao {
    private final DatabaseManager db = DatabaseManager.getInstance();

    public void enroll(int studentId, int courseId) throws DataAccessException {
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement("INSERT INTO enrollments(student_id,course_id) VALUES(?,?)")) {
            ps.setInt(1, studentId);
            ps.setInt(2, courseId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Жазылу қатесі: " + e.getMessage(), e);
        }
    }

    public boolean unenroll(int studentId, int courseId) throws DataAccessException {
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM enrollments WHERE student_id=? AND course_id=?")) {
            ps.setInt(1, studentId);
            ps.setInt(2, courseId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Жазылудан бас тарту қатесі: " + e.getMessage(), e);
        }
    }

    public boolean isEnrolled(int studentId, int courseId) throws DataAccessException {
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT 1 FROM enrollments WHERE student_id=? AND course_id=?")) {
            ps.setInt(1, studentId);
            ps.setInt(2, courseId);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        } catch (SQLException e) {
            throw new DataAccessException("Тексеру қатесі: " + e.getMessage(), e);
        }
    }

    public List<User> findStudentsByCourse(int courseId) throws DataAccessException {
        List<User> list = new ArrayList<>();
        String sql = "SELECT u.* FROM users u JOIN enrollments e ON e.student_id=u.id WHERE e.course_id=? ORDER BY u.full_name";
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, courseId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(UserFactory.create(Role.valueOf(rs.getString("role")), rs.getInt("id"),
                            rs.getString("full_name"), rs.getString("email"),
                            rs.getString("password_hash"), rs.getString("extra_info")));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new DataAccessException("Студенттерді оқу қатесі: " + e.getMessage(), e);
        }
    }
}
