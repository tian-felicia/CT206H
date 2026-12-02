package com.cafeteria;

import java.sql.Connection;
import java.sql.DatabaseMetaData;

import com.cafeteria.cli.AuthMenu;
import com.cafeteria.database.DatabaseConnection;

public class Main {

    public static void main(String[] args) {
        System.out.println("====================================================");
        System.out.println("          CAFETERIA MANAGEMENT SYSTEM");
        System.out.println("====================================================");

        try (Connection conn = DatabaseConnection.getConnection()) {
            DatabaseMetaData meta = conn.getMetaData();
            System.out.println("Ket noi MySQL thanh cong!");
            System.out.println("Database     : " + conn.getCatalog());
            System.out.println("MySQL Version: " + meta.getDatabaseProductVersion());
        } catch (Exception e) {
            System.out.println("Ket noi MySQL that bai!");
            System.out.println("Loi: " + e.getMessage());
            System.out.println("Vui long kiem tra lai MySQL Server va DatabaseConnection.java.");
            return;
        }

        new AuthMenu().show();
    }
}
