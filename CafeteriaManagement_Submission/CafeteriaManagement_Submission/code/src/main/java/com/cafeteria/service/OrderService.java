package com.cafeteria.service;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

import com.cafeteria.dao.OrderDAO;
import com.cafeteria.dao.TransactionLogDAO;
import com.cafeteria.model.Order;
import com.cafeteria.model.OrderSummary;
import com.cafeteria.model.Payment;
import com.cafeteria.model.TransactionLog;

public class OrderService {

    private final OrderDAO orderDAO;
    private final TransactionLogDAO logDAO;

    public OrderService() {
        this.orderDAO = new OrderDAO();
        this.logDAO = new TransactionLogDAO();
    }

    public List<OrderSummary> getAllOrderSummaries() throws SQLException {
        return orderDAO.getAllOrderSummaries();
    }

    public List<OrderSummary> getOrderSummariesByStatus(String status) throws SQLException {
        return orderDAO.getOrderSummariesByStatus(status);
    }

    public List<OrderSummary> getOrderSummariesByUser(int userId) throws SQLException {
        return orderDAO.getOrderSummariesByUser(userId);
    }

    public Order getOrderById(int orderId) throws SQLException {
        return orderDAO.getOrderById(orderId);
    }

    public List<String[]> getOrderDetails(int orderId) throws SQLException {
        return orderDAO.getOrderDetailRows(orderId);
    }

    public List<Payment> getPaymentsByOrderId(int orderId) throws SQLException {
        return orderDAO.getPaymentsByOrderId(orderId);
    }

    /**
     * Nhan vien xac nhan thanh toan va hoan tat don hang (Stored Procedure + Transaction).
     */
    public void confirmPaymentAndComplete(int orderId, int staffId, String transactionCode)
            throws SQLException {
        orderDAO.confirmPaymentAndComplete(orderId, staffId, transactionCode);
    }

    /**
     * Nhan vien / Admin hoan tien don hang (hoan 1 phan hoac toan bo) qua sp_Refund_Order.
     */
    public void refundOrder(int orderId, int staffId, BigDecimal refundAmount, String refundReason)
            throws SQLException {
        if (refundAmount == null || refundAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("So tien hoan phai > 0!");
        }
        if (refundReason == null || refundReason.trim().isEmpty()) {
            throw new IllegalArgumentException("Vui long nhap ly do hoan tien!");
        }
        orderDAO.refundOrder(orderId, staffId, refundAmount, refundReason.trim());
    }

    public boolean updateOrderStatus(int orderId, String newStatus, Integer staffId)
            throws SQLException {
        Order order = orderDAO.getOrderById(orderId);
        if (order == null) {
            throw new IllegalArgumentException("Khong tim thay don hang #" + orderId);
        }
        if ("COMPLETED".equals(order.getStatus()) || "CANCELLED".equals(order.getStatus())) {
            throw new IllegalStateException(
                    "Khong the doi trang thai don hang da " + order.getStatus() + "!");
        }
        if ("CANCELLED".equals(newStatus)) {
            return orderDAO.cancelOrderWithTransaction(orderId, staffId);
        }
        return orderDAO.updateOrderStatus(orderId, newStatus, staffId);
    }

    /**
     * Sinh vien tu huy don hang (chi cho phep khi trang thai la PENDING).
     */
    public boolean cancelOrderByStudent(int orderId, int userId) throws SQLException {
        Order order = orderDAO.getOrderById(orderId);
        if (order == null) {
            throw new IllegalArgumentException("Khong tim thay don hang #" + orderId);
        }
        if (order.getUserId() != userId) {
            throw new IllegalArgumentException("Ban khong co quyen huy don hang cua nguoi khac!");
        }
        if (!"PENDING".equals(order.getStatus())) {
            throw new IllegalStateException(
                    "Chi co the huy don hang dang o trang thai PENDING (hien tai: "
                            + order.getStatus() + ")!");
        }
        return orderDAO.cancelOrderWithTransaction(orderId, null);
    }

    public List<TransactionLog> getRecentLogs(int limit) throws SQLException {
        return logDAO.getRecentLogs(limit);
    }

    public List<TransactionLog> getLogsByOrderId(int orderId) throws SQLException {
        return logDAO.getLogsByOrderId(orderId);
    }

    public Map<String, Object> getRevenueSummary() throws SQLException {
        return orderDAO.getRevenueSummary();
    }

    public List<String[]> getTopSellingFoods(int limit) throws SQLException {
        return orderDAO.getTopSellingFoods(limit);
    }
}
