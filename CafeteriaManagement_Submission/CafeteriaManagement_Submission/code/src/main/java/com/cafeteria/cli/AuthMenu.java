package com.cafeteria.cli;

import com.cafeteria.model.User;
import com.cafeteria.service.AuthService;
import com.cafeteria.util.FormatUtil;
import com.cafeteria.util.InputUtil;

public class AuthMenu {

    private final AuthService authService;

    public AuthMenu() {
        this.authService = new AuthService();
    }

    public void show() {
        while (true) {
            System.out.println();
            FormatUtil.printLine(52);
            System.out.println("     HE THONG QUAN LY DAT DO AN CANTEEN");
            FormatUtil.printLine(52);
            System.out.println("1. Dang nhap");
            System.out.println("2. Dang ky tai khoan sinh vien");
            System.out.println("0. Thoat chuong trinh");
            FormatUtil.printDashLine(52);

            int choice = InputUtil.readIntInRange("Chon chuc nang: ", 0, 2);
            switch (choice) {
                case 1:
                    handleLogin();
                    break;
                case 2:
                    handleRegister();
                    break;
                case 0:
                    System.out.println("Tam biet! Hen gap lai.");
                    return;
                default:
                    break;
            }
        }
    }

    private void handleLogin() {
        System.out.println("\n=== DANG NHAP ===");
        String email = InputUtil.readNonEmptyString("Email: ");
        String password = InputUtil.readNonEmptyString("Mat khau: ");

        try {
            User user = authService.login(email, password);
            System.out.println("Dang nhap thanh cong! Vai tro: " + user.getRole());

            if ("STUDENT".equalsIgnoreCase(user.getRole())) {
                new StudentMenu(user).show();
            } else {
                new StaffAdminMenu(user).show();
            }
        } catch (Exception e) {
            System.out.println("Dang nhap that bai: " + e.getMessage());
        }
    }

    private void handleRegister() {
        System.out.println("\n=== DANG KY TAI KHOAN SINH VIEN ===");
        String studentCode = InputUtil.readNonEmptyString("Ma so sinh vien (VD: B2101235): ");
        String fullName = InputUtil.readNonEmptyString("Ho va ten: ");
        String email = InputUtil.readNonEmptyString("Email: ");
        String password = InputUtil.readNonEmptyString("Mat khau: ");
        String phone = InputUtil.readString("So dien thoai (bo trong neu khong co): ");

        try {
            User newUser = authService.registerStudent(
                    studentCode, fullName, email, password, phone);
            System.out.println("Dang ky thanh cong! User ID = " + newUser.getUserId()
                    + " (Da tao luon gio hang trong cung Transaction).");
            System.out.println("Ban co the dang nhap ngay bay gio.");
        } catch (Exception e) {
            System.out.println("Dang ky that bai: " + e.getMessage());
        }
    }
}
