package com.cafeteria.dao;

import java.math.BigDecimal;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.cafeteria.database.DatabaseConnection;
import com.cafeteria.model.Order;
import com.cafeteria.model.OrderSummary;
import com.cafeteria.model.Payment;

public class OrderDAO {

    /**
     * Goi Stored Procedure + Transaction sp_Checkout_Cart(p_user_id, p_payment_method).
     */
    public void checkoutCart(int userId, String paymentMethod) throws SQLException {
        String sql = "{CALL sp_Checkout_Cart(?, ?)}";

        try (Connection conn = DatabaseConnection.getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {

            cs.setInt(1, userId);
            cs.setString(2, paymentMethod);
            cs.execute();
        }
    }

    /**
     * Goi Stored Procedure + Transaction sp_Confirm_Payment_And_Complete(p_order_id, p_staff_id, p_transaction_code).
     */
    public void confirmPaymentAndComplete(int orderId, int staffId, String transactionCode)
            throws SQLException {
        String sql = "{CALL sp_Confirm_Payment_And_Complete(?, ?, ?)}";

        try (Connection conn = DatabaseConnection.getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {

            cs.setInt(1, orderId);
            cs.setInt(2, staffId);
            if (transactionCode == null || transactionCode.trim().isEmpty()) {
                cs.setNull(3, Types.VARCHAR);
            } else {
                cs.setString(3, transactionCode.trim());
            }
            cs.execute();
        }
    }

    /**
     * Goi Stored Procedure + Transaction sp_Refund_Order(p_order_id, p_staff_id, p_refund_amount, p_refund_reason).
     */
    public void refundOrder(int orderId, int staffId, BigDecimal refundAmount, String refundReason)
            throws SQLException {
        String sql = "{CALL sp_Refund_Order(?, ?, ?, ?)}";

        try (Connection conn = DatabaseConnection.getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {

            cs.setInt(1, orderId);
            cs.setInt(2, staffId);
            cs.setBigDecimal(3, refundAmount);
            cs.setString(4, refundReason);
            cs.execute();
        }
    }

    /**
     * Truy van VIEW vw_Order_Summary de lay danh sach tong hop don hang.
     */
    public List<OrderSummary> getAllOrderSummaries() throws SQLException {
        List<OrderSummary> list = new ArrayList<>();
        String sql = "SELECT * FROM vw_Order_Summary ORDER BY order_date DESC, order_id DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(mapOrderSummary(rs));
            }
        }
        return list;
    }

    public List<OrderSummary> getOrderSummariesByStatus(String status) throws SQLException {
        List<OrderSummary> list = new ArrayList<>();
        String sql = "SELECT * FROM vw_Order_Summary WHERE order_status = ? "
                + "ORDER BY order_date DESC, order_id DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, status);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapOrderSummary(rs));
                }
            }
        }
        return list;
    }

    public List<OrderSummary> getOrderSummariesByUser(int userId) throws SQLException {
        List<OrderSummary> list = new ArrayList<>();
        String sql = "SELECT v.* FROM vw_Order_Summary v "
                + "JOIN Orders o ON v.order_id = o.order_id "
                + "WHERE o.user_id = ? "
                + "ORDER BY v.order_date DESC, v.order_id DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapOrderSummary(rs));
                }
            }
        }
        return list;
    }

    public Order getOrderById(int orderId) throws SQLException {
        String sql = "SELECT * FROM Orders WHERE order_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Order order = new Order();
                    order.setOrderId(rs.getInt("order_id"));
                    order.setUserId(rs.getInt("user_id"));
                    int staffId = rs.getInt("staff_id");
                    order.setStaffId(rs.wasNull() ? null : staffId);
                    Timestamp ts = rs.getTimestamp("order_date");
                    if (ts != null) {
                        order.setOrderDate(ts.toLocalDateTime());
                    }
                    order.setTotalAmount(rs.getBigDecimal("total_amount"));
                    order.setStatus(rs.getString("status"));
                    return order;
                }
            }
        }
        return null;
    }

    /**
     * Lay chi tiet cac mon trong mot don hang (JOIN voi bang Foods).
     */
    public List<String[]> getOrderDetailRows(int orderId) throws SQLException {
        List<String[]> rows = new ArrayList<>();
        String sql = "SELECT od.food_id, f.food_name, od.quantity, od.price, od.subtotal "
                + "FROM Order_Details od "
                + "JOIN Foods f ON od.food_id = f.food_id "
                + "WHERE od.order_id = ? "
                + "ORDER BY od.detail_id ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new String[] {
                            String.valueOf(rs.getInt("food_id")),
                            rs.getString("food_name"),
                            String.valueOf(rs.getInt("quantity")),
                            rs.getBigDecimal("price").toPlainString(),
                            rs.getBigDecimal("subtotal").toPlainString()
                    });
                }
            }
        }
        return rows;
    }

    /**
     * Lay lich su giao dich thanh toan & hoan tien (1 Order - N Payments).
     */
    public List<Payment> getPaymentsByOrderId(int orderId) throws SQLException {
        List<Payment> list = new ArrayList<>();
        String sql = "SELECT * FROM Payments WHERE order_id = ? ORDER BY payment_id ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Payment p = new Payment();
                    p.setPaymentId(rs.getInt("payment_id"));
                    p.setOrderId(rs.getInt("order_id"));
                    p.setTransactionType(rs.getString("transaction_type"));
                    p.setMethod(rs.getString("payment_method"));
                    p.setAmount(rs.getBigDecimal("amount"));
                    p.setStatus(rs.getString("payment_status"));
                    p.setTransactionCode(rs.getString("transaction_code"));
                    p.setRefundReason(rs.getString("refund_reason"));
                    int procBy = rs.getInt("processed_by");
                    p.setProcessedBy(rs.wasNull() ? null : procBy);
                    Timestamp pDate = rs.getTimestamp("payment_date");
                    if (pDate != null) {
                        p.setPaymentDate(pDate.toLocalDateTime());
                    }
                    Timestamp cAt = rs.getTimestamp("created_at");
                    if (cAt != null) {
                        p.setCreatedAt(cAt.toLocalDateTime());
                    }
                    list.add(p);
                }
            }
        }
        return list;
    }

    /**
     * Cap nhat trang thai don hang (kich hoat Trigger trg_After_Update_Order_Status).
     */
    public boolean updateOrderStatus(int orderId, String newStatus, Integer staffId)
            throws SQLException {
        String sql = "UPDATE Orders SET status = ?, staff_id = COALESCE(?, staff_id) "
                + "WHERE order_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, newStatus);
            if (staffId == null) {
                ps.setNull(2, Types.INTEGER);
            } else {
                ps.setInt(2, staffId);
            }
            ps.setInt(3, orderId);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Huy don hang chua thanh toan trong 1 JDBC Transaction:
     * - Cap nhat Orders.status = 'CANCELLED' (Trigger tu ghi Transactions_Log)
     * - Cap nhat giao dich Payments dang PENDING -> FAILED
     */
    public boolean cancelOrderWithTransaction(int orderId, Integer staffId)
            throws SQLException {
        String updateOrderSql = "UPDATE Orders SET status = 'CANCELLED', "
                + "staff_id = COALESCE(?, staff_id) "
                + "WHERE order_id = ? AND status NOT IN ('COMPLETED', 'CANCELLED')";
        String failPaymentSql = "UPDATE Payments SET payment_status = 'FAILED' "
                + "WHERE order_id = ? AND transaction_type = 'PAYMENT' AND payment_status = 'PENDING'";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement psOrder = conn.prepareStatement(updateOrderSql);
                 PreparedStatement psPay = conn.prepareStatement(failPaymentSql)) {

                if (staffId == null) {
                    psOrder.setNull(1, Types.INTEGER);
                } else {
                    psOrder.setInt(1, staffId);
                }
                psOrder.setInt(2, orderId);

                int updated = psOrder.executeUpdate();
                if (updated == 0) {
                    conn.rollback();
                    return false;
                }

                psPay.setInt(1, orderId);
                psPay.executeUpdate();

                conn.commit();
                return true;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    /**
     * Thong ke doanh thu thuc te (tinh tong thu PAYMENT - tong hoan REFUND).
     */
    public Map<String, Object> getRevenueSummary() throws SQLException {
        Map<String, Object> stats = new LinkedHashMap<>();
        String orderSql = "SELECT "
                + "COUNT(*) AS total_orders, "
                + "SUM(CASE WHEN status = 'COMPLETED' THEN 1 ELSE 0 END) AS completed_orders, "
                + "SUM(CASE WHEN status = 'PENDING' THEN 1 ELSE 0 END) AS pending_orders, "
                + "SUM(CASE WHEN status = 'CANCELLED' THEN 1 ELSE 0 END) AS cancelled_orders "
                + "FROM Orders";
        String paySql = "SELECT "
                + "IFNULL(SUM(CASE WHEN transaction_type = 'PAYMENT' AND payment_status = 'SUCCESS' THEN amount ELSE 0 END), 0) AS total_paid, "
                + "IFNULL(SUM(CASE WHEN transaction_type = 'REFUND' AND payment_status = 'SUCCESS' THEN amount ELSE 0 END), 0) AS total_refunded "
                + "FROM Payments";

        try (Connection conn = DatabaseConnection.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(orderSql);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    stats.put("total_orders", rs.getInt("total_orders"));
                    stats.put("completed_orders", rs.getInt("completed_orders"));
                    stats.put("pending_orders", rs.getInt("pending_orders"));
                    stats.put("cancelled_orders", rs.getInt("cancelled_orders"));
                }
            }
            try (PreparedStatement ps = conn.prepareStatement(paySql);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    BigDecimal totalPaid = rs.getBigDecimal("total_paid");
                    BigDecimal totalRefunded = rs.getBigDecimal("total_refunded");
                    stats.put("total_paid", totalPaid);
                    stats.put("total_refunded", totalRefunded);
                    stats.put("net_revenue", totalPaid.subtract(totalRefunded));
                }
            }
        }
        return stats;
    }

    /**
     * Top mon an ban chay nhat (tinh tren cac don COMPLETED).
     */
    public List<String[]> getTopSellingFoods(int limit) throws SQLException {
        List<String[]> result = new ArrayList<>();
        String sql = "SELECT f.food_id, f.food_name, SUM(od.quantity) AS total_sold, "
                + "SUM(od.subtotal) AS revenue "
                + "FROM Order_Details od "
                + "JOIN Orders o ON od.order_id = o.order_id "
                + "JOIN Foods f ON od.food_id = f.food_id "
                + "WHERE o.status = 'COMPLETED' "
                + "GROUP BY f.food_id, f.food_name "
                + "ORDER BY total_sold DESC, revenue DESC "
                + "LIMIT ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    BigDecimal rev = rs.getBigDecimal("revenue");
                    result.add(new String[] {
                            String.valueOf(rs.getInt("food_id")),
                            rs.getString("food_name"),
                            String.valueOf(rs.getInt("total_sold")),
                            rev != null ? rev.toPlainString() : "0"
                    });
                }
            }
        }
        return result;
    }

    private OrderSummary mapOrderSummary(ResultSet rs) throws SQLException {
        OrderSummary s = new OrderSummary();
        s.setOrderId(rs.getInt("order_id"));
        s.setStudentCode(rs.getString("student_code"));
        s.setCustomerName(rs.getString("customer_name"));
        s.setStaffName(rs.getString("staff_name"));
        s.setTotalAmount(rs.getBigDecimal("total_amount"));
        s.setOrderStatus(rs.getString("order_status"));
        s.setPaymentMethod(rs.getString("payment_method"));
        s.setPaymentStatus(rs.getString("payment_status"));
        Timestamp ts = rs.getTimestamp("order_date");
        if (ts != null) {
            s.setOrderDate(ts.toLocalDateTime());
        }
        return s;
    }
}
