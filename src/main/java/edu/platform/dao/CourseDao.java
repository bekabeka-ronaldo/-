package edu.platform.dao;

import edu.platform.exception.DataAccessException;
import edu.platform.model.Course;
import edu.platform.util.DatabaseManager;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CourseDao implements Repository<Course> {
    private final DatabaseManager db = DatabaseManager.getInstance();

    private static final String SELECT =
            "SELECT c.*, u.full_name AS teacher_name FROM courses c JOIN users u ON u.id=c.teacher_id ";

    private Course map(ResultSet rs) throws SQLException {
        Course c = new Course(rs.getInt("id"), rs.getString("title"),
                rs.getString("description"), rs.getInt("teacher_id"));
        c.setTeacherName(rs.getString("teacher_name"));
        Date d = rs.getDate("created_at");
        if (d != null) c.setCreatedAt(d.toLocalDate());
        return c;
    }

    private List<Course> query(String sql, Integer param) throws DataAccessException {
        List<Course> list = new ArrayList<>();
        try (Connection con = db.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            if (param != null) ps.setInt(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new DataAccessException("Курстарды оқу қатесі: " + e.getMessage(), e);
        }
    }

    @Override
    public Course save(Course course) throws DataAccessException {
        String sql = "INSERT INTO courses(title,description,teacher_id) VALUES(?,?,?)";
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, new String[]{"id"})) {
            ps.setString(1, course.getTitle());
            ps.setString(2, course.getDescription());
            ps.setInt(3, course.getTeacherId());
            ps.executeUpdate();
            try (ResultSet k = ps.getGeneratedKeys()) {
                if (k.next()) course.setId(k.getInt(1));
            }
            return course;
        } catch (SQLException e) {
            throw new DataAccessException("Курсты сақтау қатесі: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Course> findById(int id) throws DataAccessException {
        List<Course> l = query(SELECT + "WHERE c.id=?", id);
        return l.isEmpty() ? Optional.empty() : Optional.of(l.get(0));
    }

    @Override
    public List<Course> findAll() throws DataAccessException {
        return query(SELECT + "ORDER BY c.title", null);
    }

    public List<Course> findByTeacher(int teacherId) throws DataAccessException {
        return query(SELECT + "WHERE c.teacher_id=? ORDER BY c.title", teacherId);
    }

    public List<Course> findByStudent(int studentId) throws DataAccessException {
        return query(SELECT + "JOIN enrollments e ON e.course_id=c.id WHERE e.student_id=? ORDER BY c.title", studentId);
    }

    @Override
    public boolean update(Course course) throws DataAccessException {
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement("UPDATE courses SET title=?, description=? WHERE id=?")) {
            ps.setString(1, course.getTitle());
            ps.setString(2, course.getDescription());
            ps.setInt(3, course.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Курсты жаңарту қатесі: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean delete(int id) throws DataAccessException {
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM courses WHERE id=?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Курсты жою қатесі: " + e.getMessage(), e);
        }
    }

    public int countStudents(int courseId) throws DataAccessException {
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM enrollments WHERE course_id=?")) {
            ps.setInt(1, courseId);
            try (ResultSet rs = ps.executeQuery()) { rs.next(); return rs.getInt(1); }
        } catch (SQLException e) {
            throw new DataAccessException("Санау қатесі: " + e.getMessage(), e);
        }
    }
}
