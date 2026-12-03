package com.cafeteria.service;

import java.sql.SQLException;
import java.util.List;

import com.cafeteria.dao.UserDAO;
import com.cafeteria.model.User;

public class AuthService {

    private final UserDAO userDAO;

    public AuthService() {
        this.userDAO = new UserDAO();
    }

    public User login(String email, String password) throws SQLException {
        User user = userDAO.getUserByEmail(email);
        if (user == null) {
            throw new IllegalArgumentException("Email khong ton tai trong he thong!");
        }
        if ("LOCKED".equalsIgnoreCase(user.getStatus())) {
            throw new IllegalStateException("Tai khoan cua ban da bi khoa (LOCKED)!");
        }
        if (!password.equals(user.getPassword())) {
            throw new IllegalArgumentException("Mat khau khong chinh xac!");
        }
        return user;
    }

    public User registerStudent(String studentCode, String fullName, String email,
                                String password, String phone) throws SQLException {
        if (userDAO.getUserByEmail(email) != null) {
            throw new IllegalArgumentException("Email nay da duoc dang ky!");
        }
        if (studentCode != null && !studentCode.isEmpty()
                && userDAO.getUserByStudentCode(studentCode) != null) {
            throw new IllegalArgumentException("Ma so sinh vien nay da ton tai!");
        }

        User user = new User();
        user.setStudentCode(studentCode);
        user.setFullName(fullName);
        user.setEmail(email);
        user.setPassword(password);
        user.setPhone(phone);
        user.setRole("STUDENT");
        user.setStatus("ACTIVE");

        int newId = userDAO.addUserWithCart(user);
        if (newId <= 0) {
            throw new SQLException("Dang ky tai khoan that bai!");
        }
        return user;
    }

    public User createStaffOrAdmin(String fullName, String email, String password,
                                   String phone, String role) throws SQLException {
        if (!"STAFF".equals(role) && !"ADMIN".equals(role)) {
            throw new IllegalArgumentException("Vai tro khong hop le (chi STAFF hoac ADMIN)!");
        }
        if (userDAO.getUserByEmail(email) != null) {
            throw new IllegalArgumentException("Email nay da ton tai!");
        }

        User user = new User();
        user.setStudentCode(null);
        user.setFullName(fullName);
        user.setEmail(email);
        user.setPassword(password);
        user.setPhone(phone);
        user.setRole(role);
        user.setStatus("ACTIVE");

        userDAO.addUserWithCart(user);
        return user;
    }

    public List<User> getAllUsers() throws SQLException {
        return userDAO.getAllUsers();
    }

    public boolean toggleUserStatus(int userId, String newStatus) throws SQLException {
        if (!"ACTIVE".equals(newStatus) && !"LOCKED".equals(newStatus)) {
            throw new IllegalArgumentException("Trang thai chi co the la ACTIVE hoac LOCKED!");
        }
        return userDAO.updateUserStatus(userId, newStatus);
    }
}
