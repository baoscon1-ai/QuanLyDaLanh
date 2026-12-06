package com.mycompany.quanlydalanh;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Tạo kết nối tới SQL Server. Các lớp khác chỉ cần gọi DBConnection.getConnection(). */
public class DBConnection {
    private static final String URL = "jdbc:sqlserver://localhost:1433;databaseName=QuanLyDaLanh;"
            + "encrypt=true;trustServerCertificate=true";
    private static final String USER = "dalanh_app";
    private static final String PASSWORD = "Dalanh@2026";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}