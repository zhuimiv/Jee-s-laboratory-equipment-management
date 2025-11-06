package com.labequipment.util;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

/**
 * 查询给定 username 的用户 id（用于测试脚本精确定位）
 * 用法：
 * java -DjdbcUrl=... -DdbUser=... -DdbPass=... -cp "target/classes;target/dependency/*" com.labequipment.util.QueryUserByUsername username
 */
public class QueryUserByUsername {
    public static void main(String[] args) throws Exception {
        if (args.length < 1) {
            System.err.println("Usage: QueryUserByUsername <username>");
            System.exit(2);
        }
        String username = args[0];
        String jdbcUrl = System.getProperty("jdbcUrl");
        String dbUser = System.getProperty("dbUser");
        String dbPass = System.getProperty("dbPass");
        try (Connection conn = (jdbcUrl!=null?java.sql.DriverManager.getConnection(jdbcUrl, dbUser, dbPass):DBUtil.getConnection())) {
            String sql = "SELECT id, avatar_path, avatar_status FROM users WHERE username = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, username);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        System.out.println(rs.getInt("id"));
                        System.out.flush();
                        return;
                    } else {
                        System.out.println("NOT_FOUND");
                        System.out.flush();
                        return;
                    }
                }
            }
        }
    }
}
