package com.grademgmt.util;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

/**
 * JDBC 连接工具类：读取 db.properties 配置，统一获取数据库连接。
 */
public class DBUtil {

    private static String url;
    private static String username;
    private static String password;

    static {
        Properties props = new Properties();
        try (InputStream in = DBUtil.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in == null) {
                throw new IllegalStateException("找不到 db.properties 配置文件");
            }
            props.load(in);
            Class.forName(props.getProperty("jdbc.driver"));
            url = props.getProperty("jdbc.url");
            username = props.getProperty("jdbc.username");

            // 部署加固：口令优先取环境变量 DB_PASSWORD，其次系统属性 db.password，
            // 最后才回落到 db.properties，避免把真实口令提交到仓库。
            String envPwd = System.getenv("DB_PASSWORD");
            if (envPwd == null) {
                envPwd = System.getProperty("db.password");
            }
            password = (envPwd != null) ? envPwd : props.getProperty("jdbc.password");
        } catch (Exception e) {
            throw new ExceptionInInitializerError("数据库配置初始化失败：" + e.getMessage());
        }
    }

    /**
     * 获取数据库连接
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, username, password);
    }

    /**
     * 释放资源
     */
    public static void close(Connection conn, Statement stmt, ResultSet rs) {
        if (rs != null) {
            try {
                rs.close();
            } catch (SQLException ignored) {
            }
        }
        if (stmt != null) {
            try {
                stmt.close();
            } catch (SQLException ignored) {
            }
        }
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException ignored) {
            }
        }
    }
}
