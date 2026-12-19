package edu.platform.dao;

import edu.platform.exception.DataAccessException;
import edu.platform.model.Lesson;
import edu.platform.util.DatabaseManager;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class LessonDao implements Repository<Lesson> {
    private final DatabaseManager db = DatabaseManager.getInstance();

    private Lesson map(ResultSet rs) throws SQLException {
        return new Lesson(rs.getInt("id"), rs.getInt("course_id"), rs.getString("title"), rs.getString("content"));
    }

    private List<Lesson> query(String sql, Integer p) throws DataAccessException {
        List<Lesson> list = new ArrayList<>();
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            if (p != null) ps.setInt(1, p);
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) list.add(map(rs)); }
            return list;
        } catch (SQLException e) {
            throw new DataAccessException("Сабақтарды оқу қатесі: " + e.getMessage(), e);
        }
    }

    @Override
    public Lesson save(Lesson l) throws DataAccessException {
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "INSERT INTO lessons(course_id,title,content) VALUES(?,?,?)", new String[]{"id"})) {
            ps.setInt(1, l.getCourseId());
            ps.setString(2, l.getTitle());
            ps.setString(3, l.getContent());
            ps.executeUpdate();
            try (ResultSet k = ps.getGeneratedKeys()) { if (k.next()) l.setId(k.getInt(1)); }
            return l;
        } catch (SQLException e) {
            throw new DataAccessException("Сабақты сақтау қатесі: " + e.getMessage(), e);
        }
    }

    @Override public Optional<Lesson> findById(int id) throws DataAccessException {
        List<Lesson> l = query("SELECT * FROM lessons WHERE id=" + Integer.valueOf(id), null);
        return l.isEmpty() ? Optional.empty() : Optional.of(l.get(0));
    }

    @Override public List<Lesson> findAll() throws DataAccessException {
        return query("SELECT * FROM lessons ORDER BY id", null);
    }

    public List<Lesson> findByCourse(int courseId) throws DataAccessException {
        return query("SELECT * FROM lessons WHERE course_id=? ORDER BY id", courseId);
    }

    @Override
    public boolean update(Lesson l) throws DataAccessException {
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement("UPDATE lessons SET title=?, content=? WHERE id=?")) {
            ps.setString(1, l.getTitle());
            ps.setString(2, l.getContent());
            ps.setInt(3, l.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Сабақты жаңарту қатесі: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean delete(int id) throws DataAccessException {
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM lessons WHERE id=?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Сабақты жою қатесі: " + e.getMessage(), e);
        }
    }
}
