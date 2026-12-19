package edu.platform.dao;

import edu.platform.exception.DataAccessException;
import edu.platform.model.Assignment;
import edu.platform.util.DatabaseManager;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AssignmentDao implements Repository<Assignment> {
    private final DatabaseManager db = DatabaseManager.getInstance();

    private static final String SELECT =
            "SELECT a.*, c.title AS course_title FROM assignments a JOIN courses c ON c.id=a.course_id ";

    private Assignment map(ResultSet rs) throws SQLException {
        Assignment a = new Assignment(rs.getInt("id"), rs.getInt("course_id"), rs.getString("title"),
                rs.getString("description"), rs.getDate("deadline").toLocalDate(), rs.getInt("max_score"));
        a.setCourseTitle(rs.getString("course_title"));
        return a;
    }

    private List<Assignment> query(String sql, Integer p) throws DataAccessException {
        List<Assignment> list = new ArrayList<>();
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            if (p != null) ps.setInt(1, p);
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) list.add(map(rs)); }
            return list;
        } catch (SQLException e) {
            throw new DataAccessException("Тапсырмаларды оқу қатесі: " + e.getMessage(), e);
        }
    }

    @Override
    public Assignment save(Assignment a) throws DataAccessException {
        String sql = "INSERT INTO assignments(course_id,title,description,deadline,max_score) VALUES(?,?,?,?,?)";
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, new String[]{"id"})) {
            ps.setInt(1, a.getCourseId());
            ps.setString(2, a.getTitle());
            ps.setString(3, a.getDescription());
            ps.setDate(4, Date.valueOf(a.getDeadline()));
            ps.setInt(5, a.getMaxScore());
            ps.executeUpdate();
            try (ResultSet k = ps.getGeneratedKeys()) { if (k.next()) a.setId(k.getInt(1)); }
            return a;
        } catch (SQLException e) {
            throw new DataAccessException("Тапсырманы сақтау қатесі: " + e.getMessage(), e);
        }
    }

    @Override public Optional<Assignment> findById(int id) throws DataAccessException {
        List<Assignment> l = query(SELECT + "WHERE a.id=?", id);
        return l.isEmpty() ? Optional.empty() : Optional.of(l.get(0));
    }

    @Override public List<Assignment> findAll() throws DataAccessException {
        return query(SELECT + "ORDER BY a.deadline", null);
    }

    public List<Assignment> findByCourse(int courseId) throws DataAccessException {
        return query(SELECT + "WHERE a.course_id=? ORDER BY a.deadline", courseId);
    }

    public List<Assignment> findByTeacher(int teacherId) throws DataAccessException {
        return query(SELECT + "WHERE c.teacher_id=? ORDER BY a.deadline", teacherId);
    }

    /** Студент жазылған курстардың тапсырмалары. */
    public List<Assignment> findByStudent(int studentId) throws DataAccessException {
        return query(SELECT + "JOIN enrollments e ON e.course_id=a.course_id WHERE e.student_id=? ORDER BY a.deadline", studentId);
    }

    @Override
    public boolean update(Assignment a) throws DataAccessException {
        String sql = "UPDATE assignments SET title=?, description=?, deadline=?, max_score=? WHERE id=?";
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, a.getTitle());
            ps.setString(2, a.getDescription());
            ps.setDate(3, Date.valueOf(a.getDeadline()));
            ps.setInt(4, a.getMaxScore());
            ps.setInt(5, a.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Тапсырманы жаңарту қатесі: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean delete(int id) throws DataAccessException {
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM assignments WHERE id=?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Тапсырманы жою қатесі: " + e.getMessage(), e);
        }
    }
}
