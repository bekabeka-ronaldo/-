package edu.platform.dao;

import edu.platform.exception.DataAccessException;
import edu.platform.model.Role;
import edu.platform.model.User;
import edu.platform.util.DatabaseManager;
import edu.platform.util.UserFactory;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UserDao implements Repository<User> {
    private final DatabaseManager db = DatabaseManager.getInstance();

    private User map(ResultSet rs) throws SQLException {
        return UserFactory.create(Role.valueOf(rs.getString("role")), rs.getInt("id"),
                rs.getString("full_name"), rs.getString("email"),
                rs.getString("password_hash"), rs.getString("extra_info"));
    }

    @Override
    public User save(User u) throws DataAccessException {
        String sql = "INSERT INTO users(full_name,email,password_hash,role,extra_info) VALUES(?,?,?,?,?)";
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, new String[]{"id"})) {
            ps.setString(1, u.getFullName());
            ps.setString(2, u.getEmail());
            ps.setString(3, u.getPasswordHash());
            ps.setString(4, u.getRole().name());
            ps.setString(5, u.getExtraInfo());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) u.setId(keys.getInt(1));
            }
            return u;
        } catch (SQLException e) {
            throw new DataAccessException("Пайдаланушыны сақтау қатесі: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<User> findById(int id) throws DataAccessException {
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM users WHERE id=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Оқу қатесі: " + e.getMessage(), e);
        }
    }

    public Optional<User> findByEmail(String email) throws DataAccessException {
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM users WHERE LOWER(email)=LOWER(?)")) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Оқу қатесі: " + e.getMessage(), e);
        }
    }

    @Override
    public List<User> findAll() throws DataAccessException {
        List<User> list = new ArrayList<>();
        try (Connection c = db.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM users ORDER BY full_name")) {
            while (rs.next()) list.add(map(rs));
            return list;
        } catch (SQLException e) {
            throw new DataAccessException("Оқу қатесі: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean update(User u) throws DataAccessException {
        String sql = "UPDATE users SET full_name=?, email=?, extra_info=? WHERE id=?";
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, u.getFullName());
            ps.setString(2, u.getEmail());
            ps.setString(3, u.getExtraInfo());
            ps.setInt(4, u.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Жаңарту қатесі: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean delete(int id) throws DataAccessException {
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM users WHERE id=?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Жою қатесі: " + e.getMessage(), e);
        }
    }
}
