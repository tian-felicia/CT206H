package com.cafeteria.cli;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import com.cafeteria.model.CartItemView;
import com.cafeteria.model.Category;
import com.cafeteria.model.Food;
import com.cafeteria.model.OrderSummary;
import com.cafeteria.model.Payment;
import com.cafeteria.model.TransactionLog;
import com.cafeteria.model.User;
import com.cafeteria.util.FormatUtil;

public class DisplayHelper {

    private DisplayHelper() {
    }

    public static void printCategories(List<Category> categories) {
        if (categories.isEmpty()) {
            System.out.println("Chua co danh muc nao.");
            return;
        }
        FormatUtil.printDashLine(46);
        System.out.printf("%-6s | %-35s%n", "ID", "Ten danh muc");
        FormatUtil.printDashLine(46);
        for (Category c : categories) {
            System.out.printf("%-6d | %-35s%n", c.getCategoryId(), c.getCategoryName());
        }
        FormatUtil.printDashLine(46);
    }

    public static void printFoods(List<Food> foods, Map<Integer, String> catMap) {
        if (foods.isEmpty()) {
            System.out.println("Khong co mon an nao phu hop.");
            return;
        }
        FormatUtil.printDashLine(88);
        System.out.printf("%-5s | %-28s | %-18s | %-14s | %-14s%n",
                "ID", "Ten mon an", "Danh muc", "Gia", "Trang thai");
        FormatUtil.printDashLine(88);
        for (Food f : foods) {
            String catName = catMap.getOrDefault(f.getCategoryId(), "#" + f.getCategoryId());
            System.out.printf("%-5d | %-28s | %-18s | %-14s | %-14s%n",
                    f.getFoodId(),
                    FormatUtil.truncate(f.getFoodName(), 28),
                    FormatUtil.truncate(catName, 18),
                    FormatUtil.formatMoney(f.getPrice()),
                    f.getStatus());
        }
        FormatUtil.printDashLine(88);
    }

    public static void printCart(List<CartItemView> items, BigDecimal totalFromFunction) {
        if (items.isEmpty()) {
            System.out.println("Gio hang cua ban dang trong!");
            return;
        }
        FormatUtil.printDashLine(94);
        System.out.printf("%-7s | %-26s | %-14s | %-5s | %-13s | %-14s%n",
                "Food ID", "Ten mon", "Don gia", "SL", "Trang thai", "Thanh tien");
        FormatUtil.printDashLine(94);
        for (CartItemView item : items) {
            System.out.printf("%-7d | %-26s | %-14s | %-5d | %-13s | %-14s%n",
                    item.getFoodId(),
                    FormatUtil.truncate(item.getFoodName(), 26),
                    FormatUtil.formatMoney(item.getUnitPrice()),
                    item.getQuantity(),
                    item.getFoodStatus(),
                    FormatUtil.formatMoney(item.getSubtotal()));
        }
        FormatUtil.printDashLine(94);
        System.out.println("TONG TIEN (tinh bang MySQL Function fn_GetCartTotal): "
                + FormatUtil.formatMoney(totalFromFunction));
    }

    public static void printOrderSummaries(List<OrderSummary> orders) {
        if (orders.isEmpty()) {
            System.out.println("Khong co don hang nao.");
            return;
        }
        FormatUtil.printDashLine(138);
        System.out.printf("%-5s | %-10s | %-20s | %-18s | %-14s | %-10s | %-13s | %-14s | %-19s%n",
                "ID", "MSSV", "Khach hang", "Nhan vien", "Tong tien", "TT Don",
                "PT Thanh toan", "TT Thanh toan", "Ngay dat");
        FormatUtil.printDashLine(138);
        for (OrderSummary o : orders) {
            System.out.printf("%-5d | %-10s | %-20s | %-18s | %-14s | %-10s | %-13s | %-14s | %-19s%n",
                    o.getOrderId(),
                    o.getStudentCode() != null ? o.getStudentCode() : "-",
                    FormatUtil.truncate(o.getCustomerName(), 20),
                    FormatUtil.truncate(o.getStaffName(), 18),
                    FormatUtil.formatMoney(o.getTotalAmount()),
                    o.getOrderStatus(),
                    o.getPaymentMethod(),
                    o.getPaymentStatus(),
                    FormatUtil.formatDateTime(o.getOrderDate()));
        }
        FormatUtil.printDashLine(138);
    }

    public static void printOrderDetails(int orderId, List<String[]> rows) {
        System.out.println("\n--- CHI TIET MON AN DON HANG #" + orderId + " ---");
        if (rows.isEmpty()) {
            System.out.println("Khong co chi tiet mon an.");
            return;
        }
        FormatUtil.printDashLine(78);
        System.out.printf("%-7s | %-28s | %-5s | %-14s | %-14s%n",
                "Food ID", "Ten mon", "SL", "Don gia", "Thanh tien");
        FormatUtil.printDashLine(78);
        for (String[] r : rows) {
            System.out.printf("%-7s | %-28s | %-5s | %-14s | %-14s%n",
                    r[0],
                    FormatUtil.truncate(r[1], 28),
                    r[2],
                    FormatUtil.formatMoney(new BigDecimal(r[3])),
                    FormatUtil.formatMoney(new BigDecimal(r[4])));
        }
        FormatUtil.printDashLine(78);
    }

    public static void printPayments(int orderId, List<Payment> payments) {
        System.out.println("\n--- LICH SU THANH TOAN / HOAN TIEN DON #" + orderId + " ---");
        if (payments.isEmpty()) {
            System.out.println("Chua co giao dich thanh toan nao.");
            return;
        }
        FormatUtil.printDashLine(134);
        System.out.printf("%-5s | %-8s | %-13s | %-14s | %-10s | %-18s | %-26s | %-19s%n",
                "ID", "Loai", "Phuong thuc", "So tien", "Trang thai",
                "Ma GD", "Ly do hoan", "Thoi gian");
        FormatUtil.printDashLine(134);
        for (Payment p : payments) {
            System.out.printf("%-5d | %-8s | %-13s | %-14s | %-10s | %-18s | %-26s | %-19s%n",
                    p.getPaymentId(),
                    p.getTransactionType(),
                    p.getMethod(),
                    FormatUtil.formatMoney(p.getAmount()),
                    p.getStatus(),
                    p.getTransactionCode() != null ? FormatUtil.truncate(p.getTransactionCode(), 18) : "-",
                    p.getRefundReason() != null ? FormatUtil.truncate(p.getRefundReason(), 26) : "-",
                    FormatUtil.formatDateTime(p.getPaymentDate() != null ? p.getPaymentDate() : p.getCreatedAt()));
        }
        FormatUtil.printDashLine(134);
    }

    public static void printTransactionLogs(List<TransactionLog> logs) {
        if (logs.isEmpty()) {
            System.out.println("Chua co nhat ky giao dich nao.");
            return;
        }
        FormatUtil.printDashLine(112);
        System.out.printf("%-6s | %-8s | %-18s | %-50s | %-19s%n",
                "Log ID", "Order ID", "Hanh dong", "Mo ta", "Thoi gian");
        FormatUtil.printDashLine(112);
        for (TransactionLog log : logs) {
            System.out.printf("%-6d | %-8s | %-18s | %-50s | %-19s%n",
                    log.getLogId(),
                    log.getOrderId() != null ? "#" + log.getOrderId() : "-",
                    FormatUtil.truncate(log.getAction(), 18),
                    FormatUtil.truncate(log.getDescription(), 50),
                    FormatUtil.formatDateTime(log.getCreatedAt()));
        }
        FormatUtil.printDashLine(112);
    }

    public static void printUsers(List<User> users) {
        if (users.isEmpty()) {
            System.out.println("Khong co nguoi dung nao.");
            return;
        }
        FormatUtil.printDashLine(112);
        System.out.printf("%-5s | %-10s | %-22s | %-28s | %-12s | %-8s | %-8s%n",
                "ID", "MSSV", "Ho ten", "Email", "SDT", "Role", "Status");
        FormatUtil.printDashLine(112);
        for (User u : users) {
            System.out.printf("%-5d | %-10s | %-22s | %-28s | %-12s | %-8s | %-8s%n",
                    u.getUserId(),
                    u.getStudentCode() != null ? u.getStudentCode() : "-",
                    FormatUtil.truncate(u.getFullName(), 22),
                    FormatUtil.truncate(u.getEmail(), 28),
                    u.getPhone() != null ? u.getPhone() : "-",
                    u.getRole(),
                    u.getStatus());
        }
        FormatUtil.printDashLine(112);
    }
}
