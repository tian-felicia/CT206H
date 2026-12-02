package com.cafeteria.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import com.cafeteria.database.DatabaseConnection;
import com.cafeteria.model.User;

public class UserDAO {

    public List<User> getAllUsers() throws SQLException {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM Users ORDER BY user_id ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                users.add(mapUser(rs));
            }
        }
        return users;
    }

    public User getUserById(int userId) throws SQLException {
        String sql = "SELECT * FROM Users WHERE user_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapUser(rs);
                }
            }
        }
        return null;
    }

    public User getUserByEmail(String email) throws SQLException {
        String sql = "SELECT * FROM Users WHERE email = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapUser(rs);
                }
            }
        }
        return null;
    }

    public User getUserByStudentCode(String studentCode) throws SQLException {
        String sql = "SELECT * FROM Users WHERE student_code = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, studentCode);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapUser(rs);
                }
            }
        }
        return null;
    }

    public boolean addUser(User user) throws SQLException {
        String sql = "INSERT INTO Users "
                + "(student_code, full_name, email, password, phone, role, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            bindUserParams(ps, user);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Them nguoi dung moi va tao luon Cart trong cung mot JDBC Transaction.
     */
    public int addUserWithCart(User user) throws SQLException {
        String insertUserSql = "INSERT INTO Users "
                + "(student_code, full_name, email, password, phone, role, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        String insertCartSql = "INSERT INTO Cart (user_id) VALUES (?)";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement psUser = conn.prepareStatement(
                    insertUserSql, Statement.RETURN_GENERATED_KEYS)) {

                bindUserParams(psUser, user);
                int affected = psUser.executeUpdate();
                if (affected == 0) {
                    conn.rollback();
                    return -1;
                }

                int newUserId;
                try (ResultSet keys = psUser.getGeneratedKeys()) {
                    if (!keys.next()) {
                        conn.rollback();
                        return -1;
                    }
                    newUserId = keys.getInt(1);
                }

                try (PreparedStatement psCart = conn.prepareStatement(insertCartSql)) {
                    psCart.setInt(1, newUserId);
                    psCart.executeUpdate();
                }

                conn.commit();
                user.setUserId(newUserId);
                return newUserId;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public boolean updateUserStatus(int userId, String status) throws SQLException {
        String sql = "UPDATE Users SET status = ? WHERE user_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        }
    }

    private void bindUserParams(PreparedStatement ps, User user) throws SQLException {
        if (user.getStudentCode() == null || user.getStudentCode().trim().isEmpty()) {
            ps.setNull(1, Types.VARCHAR);
        } else {
            ps.setString(1, user.getStudentCode().trim());
        }
        ps.setString(2, user.getFullName());
        ps.setString(3, user.getEmail());
        ps.setString(4, user.getPassword());
        ps.setString(5, user.getPhone());
        ps.setString(6, user.getRole() != null ? user.getRole() : "STUDENT");
        ps.setString(7, user.getStatus() != null ? user.getStatus() : "ACTIVE");
    }

    private User mapUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setUserId(rs.getInt("user_id"));
        user.setStudentCode(rs.getString("student_code"));
        user.setFullName(rs.getString("full_name"));
        user.setEmail(rs.getString("email"));
        user.setPassword(rs.getString("password"));
        user.setPhone(rs.getString("phone"));
        user.setRole(rs.getString("role"));
        user.setStatus(rs.getString("status"));

        Timestamp timestamp = rs.getTimestamp("created_at");
        if (timestamp != null) {
            user.setCreatedAt(timestamp.toLocalDateTime());
        }
        return user;
    }
}
