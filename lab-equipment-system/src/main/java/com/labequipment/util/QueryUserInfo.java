package com.labequipment.util;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

/**
 * 简单工具：查询并打印 users 表中指定用户名的用户名/密码/status（仅用于本地调试）
 */
public class QueryUserInfo {
    public static void main(String[] args) throws Exception {
        if (args.length < 1) {
            System.err.println("Usage: QueryUserInfo <username>");
            System.exit(2);
        }
        String username = args[0];
        try (Connection conn = DBUtil.getConnection()) {
            String sql = "SELECT username, password, status FROM users WHERE username = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, username);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        String user = rs.getString("username");
                        String pass = rs.getString("password");
                        int status = rs.getInt("status");
                        System.out.println("username=" + user);
                        System.out.println("password=" + pass);
                        System.out.println("status=" + status);
                        return;
                    } else {
                        System.out.println("NOT_FOUND");
                        return;
                    }
                }
            }
        }
    }
}
