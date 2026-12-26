package com.student.physicaltest.commons;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DBUtil {
    private static final String USER = System.getenv().getOrDefault("DB_USER", "your_db_user"); 
    private static final String PASSWORD = System.getenv().getOrDefault("DB_PASSWORD", "your_db_password"); 
    private static final String URL = "jdbc:mysql://localhost:3306/your_database?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    private static final String DRIVER = "com.mysql.cj.jdbc.Driver";

    static {
        try {
            Class.forName(DRIVER);
            System.out.println(" 数据库驱动加载成功");
        } catch (ClassNotFoundException e) {
            System.err.println("!!! 数据库驱动加载失败：" + e.getMessage());
            e.printStackTrace();
        }
    }

    // 获取数据库连接
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void close(Connection conn) {
        close(conn, null, null);
    }

    public static void close(Connection conn, PreparedStatement pstmt) {
        close(conn, pstmt, null);
    }

    //关闭资源//
    public static void close(Connection conn, PreparedStatement pstmt, ResultSet rs) {
        try {
            if (rs != null) rs.close(); 
            if (pstmt != null) pstmt.close(); 
            if (conn != null && !conn.isClosed()) conn.close(); 
        } catch (SQLException e) {
            System.err.println("!!! 数据库资源关闭失败：" + e.getMessage());
        }
    }

    //测试数据库连接//
    public static void main(String[] args) {
        try (Connection conn = getConnection()) {
            System.out.println(" 数据库连接成功！");
        } catch (SQLException e) {
            System.err.println("!!! 数据库连接失败：" + e.getMessage());
        }
    }
}