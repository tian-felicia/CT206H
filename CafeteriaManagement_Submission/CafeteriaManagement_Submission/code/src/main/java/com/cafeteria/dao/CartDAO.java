package com.cafeteria.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.cafeteria.database.DatabaseConnection;
import com.cafeteria.model.CartItemView;

public class CartDAO {

    /**
     * Lay cart_id cua user; neu chua co thi tu dong tao moi.
     */
    public int getOrCreateCartId(int userId) throws SQLException {
        String selectSql = "SELECT cart_id FROM Cart WHERE user_id = ?";

        try (Connection conn = DatabaseConnection.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(selectSql)) {
                ps.setInt(1, userId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return rs.getInt("cart_id");
                    }
                }
            }

            String insertSql = "INSERT INTO Cart (user_id) VALUES (?)";
            try (PreparedStatement ps = conn.prepareStatement(
                    insertSql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, userId);
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        return keys.getInt(1);
                    }
                }
            }
        }
        throw new SQLException("Khong the tao gio hang cho user_id = " + userId);
    }

    public List<CartItemView> getCartItems(int userId) throws SQLException {
        List<CartItemView> items = new ArrayList<>();
        String sql = "SELECT cd.cart_detail_id, cd.food_id, f.food_name, "
                + "f.price, cd.quantity, f.status AS food_status, "
                + "(cd.quantity * f.price) AS subtotal "
                + "FROM Cart c "
                + "JOIN Cart_Details cd ON c.cart_id = cd.cart_id "
                + "JOIN Foods f ON cd.food_id = f.food_id "
                + "WHERE c.user_id = ? "
                + "ORDER BY cd.cart_detail_id ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    CartItemView item = new CartItemView();
                    item.setCartDetailId(rs.getInt("cart_detail_id"));
                    item.setFoodId(rs.getInt("food_id"));
                    item.setFoodName(rs.getString("food_name"));
                    item.setUnitPrice(rs.getBigDecimal("price"));
                    item.setQuantity(rs.getInt("quantity"));
                    item.setFoodStatus(rs.getString("food_status"));
                    item.setSubtotal(rs.getBigDecimal("subtotal"));
                    items.add(item);
                }
            }
        }
        return items;
    }

    /**
     * Them mon vao gio hang (neu mon da ton tai trong gio thi cong don so luong).
     */
    public boolean addOrIncrementItem(int userId, int foodId, int quantity)
            throws SQLException {
        int cartId = getOrCreateCartId(userId);
        String sql = "INSERT INTO Cart_Details (cart_id, food_id, quantity) "
                + "VALUES (?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE quantity = quantity + VALUES(quantity)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, cartId);
            ps.setInt(2, foodId);
            ps.setInt(3, quantity);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateItemQuantity(int userId, int foodId, int newQuantity)
            throws SQLException {
        int cartId = getOrCreateCartId(userId);
        String sql = "UPDATE Cart_Details SET quantity = ? "
                + "WHERE cart_id = ? AND food_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, newQuantity);
            ps.setInt(2, cartId);
            ps.setInt(3, foodId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean removeItem(int userId, int foodId) throws SQLException {
        int cartId = getOrCreateCartId(userId);
        String sql = "DELETE FROM Cart_Details WHERE cart_id = ? AND food_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, cartId);
            ps.setInt(2, foodId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean clearCart(int userId) throws SQLException {
        int cartId = getOrCreateCartId(userId);
        String sql = "DELETE FROM Cart_Details WHERE cart_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, cartId);
            return ps.executeUpdate() >= 0;
        }
    }

    /**
     * Goi MySQL FUNCTION fn_GetCartTotal(p_user_id) de tinh tong tien gio hang.
     */
    public BigDecimal getCartTotalByFunction(int userId) throws SQLException {
        String sql = "SELECT fn_GetCartTotal(?) AS cart_total";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    BigDecimal total = rs.getBigDecimal("cart_total");
                    return total != null ? total : BigDecimal.ZERO;
                }
            }
        }
        return BigDecimal.ZERO;
    }
}
