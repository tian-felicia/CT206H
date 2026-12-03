package com.cafeteria.cli;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

import com.cafeteria.model.CartItemView;
import com.cafeteria.model.Category;
import com.cafeteria.model.Food;
import com.cafeteria.model.Order;
import com.cafeteria.model.OrderSummary;
import com.cafeteria.model.User;
import com.cafeteria.service.CartService;
import com.cafeteria.service.MenuService;
import com.cafeteria.service.OrderService;
import com.cafeteria.util.FormatUtil;
import com.cafeteria.util.InputUtil;

public class StudentMenu {

    private final User currentUser;
    private final MenuService menuService;
    private final CartService cartService;
    private final OrderService orderService;

    public StudentMenu(User currentUser) {
        this.currentUser = currentUser;
        this.menuService = new MenuService();
        this.cartService = new CartService();
        this.orderService = new OrderService();
    }

    public void show() {
        while (true) {
            System.out.println();
            FormatUtil.printLine(60);
            System.out.printf("   MENU SINH VIEN - Xin chao: %s (%s)%n",
                    currentUser.getFullName(),
                    currentUser.getStudentCode() != null ? currentUser.getStudentCode() : "SV");
            FormatUtil.printLine(60);
            System.out.println("1. Xem thuc don dang phuc vu (AVAILABLE)");
            System.out.println("2. Tim kiem mon an / Loc theo danh muc");
            System.out.println("3. Them mon vao gio hang");
            System.out.println("4. Xem gio hang & Tong tien (Function fn_GetCartTotal)");
            System.out.println("5. Cap nhat so luong / Xoa mon trong gio hang");
            System.out.println("6. Dat hang & Thanh toan (Stored Procedure sp_Checkout_Cart)");
            System.out.println("7. Xem don hang cua toi & Lich su thanh toan (vw_Order_Summary)");
            System.out.println("8. Huy don hang dang cho (PENDING)");
            System.out.println("0. Dang xuat");
            FormatUtil.printDashLine(60);

            int choice = InputUtil.readIntInRange("Chon chuc nang: ", 0, 8);
            try {
                switch (choice) {
                    case 1:
                        handleViewMenu();
                        break;
                    case 2:
                        handleSearchOrFilterMenu();
                        break;
                    case 3:
                        handleAddToCart();
                        break;
                    case 4:
                        handleViewCart();
                        break;
                    case 5:
                        handleUpdateOrRemoveCartItem();
                        break;
                    case 6:
                        handleCheckout();
                        break;
                    case 7:
                        handleViewMyOrders();
                        break;
                    case 8:
                        handleCancelMyOrder();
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

    private void handleViewMenu() throws SQLException {
        System.out.println("\n    THUC DON CANTEEN DANG PHUC VU    ");
        Map<Integer, String> catMap = menuService.getCategoryNameMap();
        List<Food> foods = menuService.getAvailableFoods();
        DisplayHelper.printFoods(foods, catMap);
    }

    private void handleSearchOrFilterMenu() throws SQLException {
        System.out.println("\n1. Tim theo ten mon an");
        System.out.println("2. Loc theo danh muc");
        int sub = InputUtil.readIntInRange("Chon: ", 1, 2);
        Map<Integer, String> catMap = menuService.getCategoryNameMap();

        if (sub == 1) {
            String keyword = InputUtil.readNonEmptyString("Nhap tu khoa ten mon: ");
            List<Food> foods = menuService.searchFoods(keyword);
            DisplayHelper.printFoods(foods, catMap);
        } else {
            List<Category> categories = menuService.getAllCategories();
            DisplayHelper.printCategories(categories);
            int catId = InputUtil.readInt("Nhap ID danh muc: ");
            List<Food> foods = menuService.getFoodsByCategory(catId);
            DisplayHelper.printFoods(foods, catMap);
        }
    }

    private void handleAddToCart() throws SQLException {
        handleViewMenu();
        int foodId = InputUtil.readInt("Nhap Food ID muon them vao gio: ");
        int quantity = InputUtil.readInt("Nhap so luong: ");
        cartService.addToCart(currentUser.getUserId(), foodId, quantity);
        System.out.println("Da them mon vao gio hang thanh cong!");
    }

    private void handleViewCart() throws SQLException {
        System.out.println("\n    GIO HANG CUA BAN    ");
        List<CartItemView> items = cartService.getCartItems(currentUser.getUserId());
        BigDecimal total = cartService.getCartTotal(currentUser.getUserId());
        DisplayHelper.printCart(items, total);
    }

    private void handleUpdateOrRemoveCartItem() throws SQLException {
        handleViewCart();
        List<CartItemView> items = cartService.getCartItems(currentUser.getUserId());
        if (items.isEmpty()) {
            return;
        }
        System.out.println("\n1. Cap nhat so luong mon");
        System.out.println("2. Xoa 1 mon khoi gio");
        System.out.println("3. Xoa toan bo gio hang");
        System.out.println("0. Quay lai");
        int sub = InputUtil.readIntInRange("Chon: ", 0, 3);

        if (sub == 1) {
            int foodId = InputUtil.readInt("Nhap Food ID can cap nhat: ");
            int newQty = InputUtil.readInt("Nhap so luong moi (0 de xoa): ");
            if (cartService.updateCartItemQuantity(currentUser.getUserId(), foodId, newQty)) {
                System.out.println("Cap nhat gio hang thanh cong!");
            } else {
                System.out.println("Khong tim thay mon nay trong gio hang!");
            }
        } else if (sub == 2) {
            int foodId = InputUtil.readInt("Nhap Food ID can xoa: ");
            if (cartService.removeCartItem(currentUser.getUserId(), foodId)) {
                System.out.println("Da xoa mon khoi gio hang!");
            } else {
                System.out.println("Khong tim thay mon nay trong gio hang!");
            }
        } else if (sub == 3) {
            if (InputUtil.readConfirmation("Ban chac chan muon xoa sach gio hang?")) {
                cartService.clearCart(currentUser.getUserId());
                System.out.println("Da lam trong gio hang!");
            }
        }
    }

    private void handleCheckout() throws SQLException {
        handleViewCart();
        List<CartItemView> items = cartService.getCartItems(currentUser.getUserId());
        if (items.isEmpty()) {
            return;
        }

        System.out.println("\nChon phuong thuc thanh toan:");
        System.out.println("1. CASH (Tien mat tai quay)");
        System.out.println("2. MOMO (Vi dien tu - tu huy sau 30 phut neu chua thanh toan)");
        System.out.println("3. BANK_TRANSFER (Chuyen khoan - tu huy sau 30 phut neu chua thanh toan)");
        int pmChoice = InputUtil.readIntInRange("Chon (1-3): ", 1, 3);
        String paymentMethod = pmChoice == 1 ? "CASH" : (pmChoice == 2 ? "MOMO" : "BANK_TRANSFER");

        if (!InputUtil.readConfirmation("Xac nhan dat hang voi phuong thuc " + paymentMethod + "?")) {
            System.out.println("Da huy thao tac dat hang.");
            return;
        }

        cartService.checkout(currentUser.getUserId(), paymentMethod);
        System.out.println("Dat hang thanh cong! (Da chay Transaction sp_Checkout_Cart: "
                + "Trigger kiem tra trang thai mon, tinh tong tien, tao Payments, ghi log & xoa gio hang)");
    }

    private void handleViewMyOrders() throws SQLException {
        System.out.println("\n    LICH SU DON HANG CUA BAN    ");
        List<OrderSummary> orders = orderService.getOrderSummariesByUser(currentUser.getUserId());
        DisplayHelper.printOrderSummaries(orders);

        if (!orders.isEmpty() && InputUtil.readConfirmation("Ban co muon xem chi tiet & thanh toan cua mot don?")) {
            int orderId = InputUtil.readInt("Nhap Order ID: ");
            Order order = orderService.getOrderById(orderId);
            if (order == null || order.getUserId() != currentUser.getUserId()) {
                System.out.println("Khong tim thay don hang #" + orderId + " cua ban!");
                return;
            }
            DisplayHelper.printOrderDetails(orderId, orderService.getOrderDetails(orderId));
            DisplayHelper.printPayments(orderId, orderService.getPaymentsByOrderId(orderId));
        }
    }

    private void handleCancelMyOrder() throws SQLException {
        System.out.println("\n    HUY DON HANG    ");
        List<OrderSummary> orders = orderService.getOrderSummariesByUser(currentUser.getUserId());
        DisplayHelper.printOrderSummaries(orders);
        if (orders.isEmpty()) {
            return;
        }

        int orderId = InputUtil.readInt("Nhap Order ID muon huy (chi huy duoc don PENDING): ");
        if (!InputUtil.readConfirmation("Xac nhan huy don hang #" + orderId + "?")) {
            return;
        }

        if (orderService.cancelOrderByStudent(orderId, currentUser.getUserId())) {
            System.out.println("Da huy don hang #" + orderId
                    + " thanh cong! (Trigger da tu dong ghi Transactions_Log & cap nhat Payments -> FAILED)");
        } else {
            System.out.println("Khong the huy don hang #" + orderId);
        }
    }
}
