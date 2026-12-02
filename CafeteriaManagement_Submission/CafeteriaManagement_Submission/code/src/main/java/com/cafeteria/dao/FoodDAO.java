package com.cafeteria.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import com.cafeteria.database.DatabaseConnection;
import com.cafeteria.model.Food;

public class FoodDAO {

    public List<Food> getAllFoods() throws SQLException {
        List<Food> foods = new ArrayList<>();
        String sql = "SELECT * FROM Foods ORDER BY category_id ASC, food_id ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                foods.add(mapFood(rs));
            }
        }
        return foods;
    }

    public List<Food> getAvailableFoods() throws SQLException {
        List<Food> foods = new ArrayList<>();
        String sql = "SELECT * FROM Foods WHERE status = 'AVAILABLE' "
                + "ORDER BY category_id ASC, food_id ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                foods.add(mapFood(rs));
            }
        }
        return foods;
    }

    public List<Food> searchFoodsByName(String keyword) throws SQLException {
        List<Food> foods = new ArrayList<>();
        // Tan dung index idx_food_name khi tim kiem
        String sql = "SELECT * FROM Foods WHERE food_name LIKE ? AND status <> 'DISCONTINUED' "
                + "ORDER BY food_id ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, "%" + keyword + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    foods.add(mapFood(rs));
                }
            }
        }
        return foods;
    }

    public List<Food> getFoodsByCategory(int categoryId) throws SQLException {
        List<Food> foods = new ArrayList<>();
        String sql = "SELECT * FROM Foods WHERE category_id = ? AND status <> 'DISCONTINUED' "
                + "ORDER BY food_id ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, categoryId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    foods.add(mapFood(rs));
                }
            }
        }
        return foods;
    }

    public Food getFoodById(int foodId) throws SQLException {
        String sql = "SELECT * FROM Foods WHERE food_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, foodId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapFood(rs);
                }
            }
        }
        return null;
    }

    public boolean addFood(Food food) throws SQLException {
        String sql = "INSERT INTO Foods (category_id, food_name, price, status) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, food.getCategoryId());
            ps.setString(2, food.getFoodName());
            ps.setBigDecimal(3, food.getPrice());
            ps.setString(4, food.getStatus() != null ? food.getStatus() : "AVAILABLE");
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateFood(int foodId, String foodName, BigDecimal price, String status)
            throws SQLException {
        String sql = "UPDATE Foods SET food_name = ?, price = ?, status = ? WHERE food_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, foodName);
            ps.setBigDecimal(2, price);
            ps.setString(3, status);
            ps.setInt(4, foodId);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Doi nhanh trang thai mon an (AVAILABLE / SOLD_OUT / DISCONTINUED) theo thuc te quan an.
     */
    public boolean updateFoodStatus(int foodId, String status) throws SQLException {
        String sql = "UPDATE Foods SET status = ? WHERE food_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setInt(2, foodId);
            return ps.executeUpdate() > 0;
        }
    }

    private Food mapFood(ResultSet rs) throws SQLException {
        Food food = new Food();
        food.setFoodId(rs.getInt("food_id"));
        food.setCategoryId(rs.getInt("category_id"));
        food.setFoodName(rs.getString("food_name"));
        food.setPrice(rs.getBigDecimal("price"));
        food.setStatus(rs.getString("status"));
        Timestamp created = rs.getTimestamp("created_at");
        if (created != null) {
            food.setCreatedAt(created.toLocalDateTime());
        }
        Timestamp updated = rs.getTimestamp("updated_at");
        if (updated != null) {
            food.setUpdatedAt(updated.toLocalDateTime());
        }
        return food;
    }
}
