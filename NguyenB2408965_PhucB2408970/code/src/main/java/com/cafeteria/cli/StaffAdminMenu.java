package com.cafeteria.cli;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

import com.cafeteria.model.Category;
import com.cafeteria.model.Food;
import com.cafeteria.model.OrderSummary;
import com.cafeteria.model.TransactionLog;
import com.cafeteria.model.User;
import com.cafeteria.service.AuthService;
import com.cafeteria.service.MenuService;
import com.cafeteria.service.OrderService;
import com.cafeteria.util.FormatUtil;
import com.cafeteria.util.InputUtil;

public class StaffAdminMenu {

    private final User currentUser;
    private final MenuService menuService;
    private final OrderService orderService;
    private final AuthService authService;

    public StaffAdminMenu(User currentUser) {
        this.currentUser = currentUser;
        this.menuService = new MenuService();
        this.orderService = new OrderService();
        this.authService = new AuthService();
    }

    public void show() {
        boolean isAdmin = "ADMIN".equalsIgnoreCase(currentUser.getRole());

        while (true) {
            System.out.println();
            FormatUtil.printLine(66);
            System.out.printf("   MENU %s - Xin chao: %s%n",
                    currentUser.getRole(), currentUser.getFullName());
            FormatUtil.printLine(66);
            System.out.println("1. Xem danh sach don hang (View vw_Order_Summary)");
            System.out.println("2. Xem chi tiet mon & Lich su thanh toan/hoan tien cua don");
            System.out.println("3. Xac nhan thanh toan & Hoan tat don (SP sp_Confirm_Payment_And_Complete)");
            System.out.println("4. Hoan tien don hang - Toan bo / 1 phan (SP sp_Refund_Order)");
            System.out.println("5. Cap nhat trang thai don hang (CONFIRMED / PREPARING / CANCELLED)");
            System.out.println("6. Quan ly mon an (Xem / Them / Sua / Doi trang thai SOLD_OUT)");
            System.out.println("7. Quan ly danh muc mon an");
            System.out.println("8. Xem Nhat ky giao dich (Transactions_Log) & Thong ke doanh thu");
            if (isAdmin) {
                System.out.println("9. [ADMIN] Quan ly tai khoan nguoi dung");
            }
            System.out.println("0. Dang xuat");
            FormatUtil.printDashLine(66);

            int maxChoice = isAdmin ? 9 : 8;
            int choice = InputUtil.readIntInRange("Chon chuc nang: ", 0, maxChoice);

            try {
                switch (choice) {
                    case 1:
                        handleViewOrders();
                        break;
                    case 2:
                        handleViewOrderDetailAndPayments();
                        break;
                    case 3:
                        handleConfirmPaymentAndComplete();
                        break;
                    case 4:
                        handleRefundOrder();
                        break;
                    case 5:
                        handleUpdateOrderStatus();
                        break;
                    case 6:
                        handleManageFoods();
                        break;
                    case 7:
                        handleManageCategories();
                        break;
                    case 8:
                        handleLogsAndRevenue();
                        break;
                    case 9:
                        if (isAdmin) {
                            handleManageUsers();
                        }
                        break;
                    case 0:
                        System.out.println("Da dang xuat!");
                        return;
                    default:
                        break;
                }
            } catch (Exception e) {
                System.out.println("Loi: " + e.getMessage());
            }
            InputUtil.pressEnterToContinue();
        }
    }

    private void handleViewOrders() throws SQLException {
        System.out.println("\n1. Tat ca don hang");
        System.out.println("2. Don dang cho (PENDING)");
        System.out.println("3. Don da xac nhan / dang lam (CONFIRMED / PREPARING)");
        System.out.println("4. Don hoan tat (COMPLETED)");
        System.out.println("5. Don da huy (CANCELLED)");
        int sub = InputUtil.readIntInRange("Chon: ", 1, 5);

        List<OrderSummary> orders;
        switch (sub) {
            case 2:
                orders = orderService.getOrderSummariesByStatus("PENDING");
                break;
            case 3:
                orders = orderService.getOrderSummariesByStatus("CONFIRMED");
                orders.addAll(orderService.getOrderSummariesByStatus("PREPARING"));
                break;
            case 4:
                orders = orderService.getOrderSummariesByStatus("COMPLETED");
                break;
            case 5:
                orders = orderService.getOrderSummariesByStatus("CANCELLED");
                break;
            default:
                orders = orderService.getAllOrderSummaries();
                break;
        }
        DisplayHelper.printOrderSummaries(orders);
    }

    private void handleViewOrderDetailAndPayments() throws SQLException {
        int orderId = InputUtil.readInt("Nhap Order ID can xem chi tiet: ");
        if (orderService.getOrderById(orderId) == null) {
            System.out.println("Khong tim thay don hang #" + orderId + "!");
            return;
        }
        DisplayHelper.printOrderDetails(orderId, orderService.getOrderDetails(orderId));
        DisplayHelper.printPayments(orderId, orderService.getPaymentsByOrderId(orderId));
    }

    private void handleConfirmPaymentAndComplete() throws SQLException {
        System.out.println("\n    XAC NHAN THANH TOAN & HOAN TAT DON    ");
        DisplayHelper.printOrderSummaries(orderService.getAllOrderSummaries());
        int orderId = InputUtil.readInt("Nhap Order ID can xac nhan thanh toan: ");
        String txnCode = InputUtil.readString(
                "Nhap ma giao dich (VD: MOMO_TXN_123, bo trong neu thu tien mat): ");

        if (!InputUtil.readConfirmation("Xac nhan da thu tien va hoan tat don #" + orderId + "?")) {
            return;
        }
        orderService.confirmPaymentAndComplete(orderId, currentUser.getUserId(), txnCode);
        System.out.println("Thanh cong! (Da chay SP sp_Confirm_Payment_And_Complete: "
                + "Payments -> SUCCESS, Orders -> COMPLETED, Trigger tu ghi log)");
    }

    private void handleRefundOrder() throws SQLException {
        System.out.println("\n    HOAN TIEN DON HANG (SP sp_Refund_Order)    ");
        DisplayHelper.printOrderSummaries(orderService.getAllOrderSummaries());
        int orderId = InputUtil.readInt("Nhap Order ID can hoan tien: ");
        DisplayHelper.printPayments(orderId, orderService.getPaymentsByOrderId(orderId));

        BigDecimal refundAmount = InputUtil.readPositiveBigDecimal("Nhap so tien hoan (VND): ");
        String reason = InputUtil.readNonEmptyString("Nhap ly do hoan tien: ");

        if (!InputUtil.readConfirmation("Xac nhan hoan " + FormatUtil.formatMoney(refundAmount)
                + " cho don #" + orderId + "?")) {
            return;
        }

        orderService.refundOrder(orderId, currentUser.getUserId(), refundAmount, reason);
        System.out.println("Hoan tien thanh cong! (Da tao giao dich REFUND moi trong Payments & ghi Transactions_Log)");
    }

    private void handleUpdateOrderStatus() throws SQLException {
        System.out.println("\n    CAP NHAT TRANG THAI DON HANG    ");
        DisplayHelper.printOrderSummaries(orderService.getAllOrderSummaries());
        int orderId = InputUtil.readInt("Nhap Order ID: ");

        System.out.println("Chon trang thai moi:");
        System.out.println("1. CONFIRMED (Da xac nhan)");
        System.out.println("2. PREPARING (Dang che bien)");
        System.out.println("3. CANCELLED (Huy don chua thanh toan)");
        int stChoice = InputUtil.readIntInRange("Chon (1-3): ", 1, 3);
        String newStatus = stChoice == 1 ? "CONFIRMED" : (stChoice == 2 ? "PREPARING" : "CANCELLED");

        if (orderService.updateOrderStatus(orderId, newStatus, currentUser.getUserId())) {
            System.out.println("Cap nhat trang thai don #" + orderId + " -> " + newStatus + " thanh cong!");
            System.out.println("(Trigger trg_After_Update_Order_Status da tu dong ghi Transactions_Log)");
        } else {
            System.out.println("Cap nhat trang thai that bai!");
        }
    }

    private void handleManageFoods() throws SQLException {
        System.out.println("\n    QUAN LY MON AN    ");
        Map<Integer, String> catMap = menuService.getCategoryNameMap();
        DisplayHelper.printFoods(menuService.getAllFoods(), catMap);

        System.out.println("\n1. Them mon an moi");
        System.out.println("2. Cap nhat ten / gia / trang thai mon an");
        System.out.println("3. Doi nhanh trang thai mon (AVAILABLE / SOLD_OUT / DISCONTINUED)");
        System.out.println("0. Quay lai");
        int sub = InputUtil.readIntInRange("Chon: ", 0, 3);

        if (sub == 1) {
            DisplayHelper.printCategories(menuService.getAllCategories());
            int catId = InputUtil.readInt("Chon Category ID: ");
            String name = InputUtil.readNonEmptyString("Ten mon an: ");
            BigDecimal price = InputUtil.readPositiveBigDecimal("Gia (VND): ");
            String status = readFoodStatusChoice();
            if (menuService.addFood(catId, name, price, status)) {
                System.out.println("Them mon an thanh cong!");
            }
        } else if (sub == 2) {
            int foodId = InputUtil.readInt("Nhap Food ID can sua: ");
            Food existing = menuService.getFoodById(foodId);
            if (existing == null) {
                System.out.println("Khong tim thay mon an #" + foodId);
                return;
            }
            System.out.println("Dang sua: " + existing.getFoodName());
            String name = InputUtil.readNonEmptyString("Ten moi: ");
            BigDecimal price = InputUtil.readPositiveBigDecimal("Gia moi (VND): ");
            String status = readFoodStatusChoice();
            if (menuService.updateFood(foodId, name, price, status)) {
                System.out.println("Cap nhat mon an thanh cong!");
            }
        } else if (sub == 3) {
            int foodId = InputUtil.readInt("Nhap Food ID can doi trang thai: ");
            String status = readFoodStatusChoice();
            if (menuService.updateFoodStatus(foodId, status)) {
                System.out.println("Da doi trang thai mon #" + foodId + " -> " + status);
            }
        }
    }

    private String readFoodStatusChoice() {
        System.out.println("Chon trang thai: 1. AVAILABLE (Dang ban) | 2. SOLD_OUT (Tam het hom nay) | 3. DISCONTINUED (Ngung ban)");
        int st = InputUtil.readIntInRange("Chon (1-3): ", 1, 3);
        if (st == 1) {
            return "AVAILABLE";
        }
        return st == 2 ? "SOLD_OUT" : "DISCONTINUED";
    }

    private void handleManageCategories() throws SQLException {
        System.out.println("\n    QUAN LY DANH MUC    ");
        List<Category> categories = menuService.getAllCategories();
        DisplayHelper.printCategories(categories);

        System.out.println("\n1. Them danh muc moi");
        System.out.println("2. Doi ten danh muc");
        System.out.println("0. Quay lai");
        int sub = InputUtil.readIntInRange("Chon: ", 0, 2);

        if (sub == 1) {
            String name = InputUtil.readNonEmptyString("Nhap ten danh muc moi: ");
            if (menuService.addCategory(name)) {
                System.out.println("Them danh muc thanh cong!");
            }
        } else if (sub == 2) {
            int catId = InputUtil.readInt("Nhap Category ID can sua: ");
            String newName = InputUtil.readNonEmptyString("Nhap ten moi: ");
            if (menuService.updateCategory(catId, newName)) {
                System.out.println("Cap nhat danh muc thanh cong!");
            }
        }
    }

    private void handleLogsAndRevenue() throws SQLException {
        System.out.println("\n1. Xem 20 nhat ky giao dich gan nhat (Transactions_Log)");
        System.out.println("2. Xem nhat ky theo Order ID");
        System.out.println("3. Thong ke doanh thu thuc te & Top 5 mon ban chay");
        int sub = InputUtil.readIntInRange("Chon: ", 1, 3);

        if (sub == 1) {
            List<TransactionLog> logs = orderService.getRecentLogs(20);
            DisplayHelper.printTransactionLogs(logs);
        } else if (sub == 2) {
            int orderId = InputUtil.readInt("Nhap Order ID: ");
            DisplayHelper.printTransactionLogs(orderService.getLogsByOrderId(orderId));
        } else {
            handleRevenueStats();
        }
    }

    private void handleRevenueStats() throws SQLException {
        System.out.println("\n    THONG KE DOANH THU THUC TE    ");
        Map<String, Object> stats = orderService.getRevenueSummary();
        FormatUtil.printDashLine(54);
        System.out.println("Tong so don hang         : " + stats.get("total_orders"));
        System.out.println("Don hoan tat (COMPLETED) : " + stats.get("completed_orders"));
        System.out.println("Don dang cho (PENDING)   : " + stats.get("pending_orders"));
        System.out.println("Don da huy (CANCELLED)   : " + stats.get("cancelled_orders"));
        FormatUtil.printDashLine(54);
        System.out.println("Tong thu (PAYMENT)       : "
                + FormatUtil.formatMoney((BigDecimal) stats.get("total_paid")));
        System.out.println("Tong hoan tien (REFUND)  : "
                + FormatUtil.formatMoney((BigDecimal) stats.get("total_refunded")));
        System.out.println("DOANH THU THUC TE (NET)  : "
                + FormatUtil.formatMoney((BigDecimal) stats.get("net_revenue")));
        FormatUtil.printDashLine(54);

        System.out.println("\n--- TOP 5 MON AN BAN CHAY NHAT ---");
        List<String[]> topFoods = orderService.getTopSellingFoods(5);
        if (topFoods.isEmpty()) {
            System.out.println("Chua co du lieu ban hang (can co don COMPLETED).");
            return;
        }
        FormatUtil.printDashLine(68);
        System.out.printf("%-7s | %-28s | %-10s | %-14s%n",
                "Food ID", "Ten mon", "Da ban", "Doanh thu");
        FormatUtil.printDashLine(68);
        for (String[] row : topFoods) {
            System.out.printf("%-7s | %-28s | %-10s | %-14s%n",
                    row[0],
                    FormatUtil.truncate(row[1], 28),
                    row[2],
                    FormatUtil.formatMoney(new BigDecimal(row[3])));
        }
        FormatUtil.printDashLine(68);
    }

    private void handleManageUsers() throws SQLException {
        System.out.println("\n    QUAN LY TAI KHOAN NGUOI DUNG    ");
        DisplayHelper.printUsers(authService.getAllUsers());

        System.out.println("\n1. Khoa / Mo khoa tai khoan");
        System.out.println("2. Tao tai khoan STAFF / ADMIN");
        System.out.println("0. Quay lai");
        int sub = InputUtil.readIntInRange("Chon: ", 0, 2);

        if (sub == 1) {
            int userId = InputUtil.readInt("Nhap User ID: ");
            if (userId == currentUser.getUserId()) {
                System.out.println("Khong the tu khoa tai khoan cua chinh minh!");
                return;
            }
            System.out.println("1. ACTIVE | 2. LOCKED");
            int st = InputUtil.readIntInRange("Chon trang thai: ", 1, 2);
            String status = st == 1 ? "ACTIVE" : "LOCKED";
            if (authService.toggleUserStatus(userId, status)) {
                System.out.println("Da cap nhat trang thai user #" + userId + " -> " + status);
            } else {
                System.out.println("Khong tim thay user #" + userId);
            }
        } else if (sub == 2) {
            String fullName = InputUtil.readNonEmptyString("Ho ten: ");
            String email = InputUtil.readNonEmptyString("Email: ");
            String password = InputUtil.readNonEmptyString("Mat khau: ");
            String phone = InputUtil.readString("So dien thoai: ");
            System.out.println("Vai tro: 1. STAFF | 2. ADMIN");
            int r = InputUtil.readIntInRange("Chon: ", 1, 2);
            String role = r == 1 ? "STAFF" : "ADMIN";
            authService.createStaffOrAdmin(fullName, email, password, phone, role);
            System.out.println("Tao tai khoan " + role + " thanh cong!");
        }
    }
}
