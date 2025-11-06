package com.labequipment.util;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

/**
 * 简单查询：列出 avatar_status='pending' 的用户 id 和 username（按 id 降序）
 * 用法：
 * mvn -DskipTests compile exec:java -Dexec.mainClass=com.labequipment.util.QueryPendingAvatars -DjdbcUrl=... -DdbUser=... -DdbPass=...
 */
public class QueryPendingAvatars {
    public static void main(String[] args) throws Exception {
        String jdbcUrl = System.getProperty("jdbcUrl");
        String dbUser = System.getProperty("dbUser");
        String dbPass = System.getProperty("dbPass");
        try (Connection conn = (jdbcUrl!=null?java.sql.DriverManager.getConnection(jdbcUrl, dbUser, dbPass):DBUtil.getConnection())) {
            String sql = "SELECT id, username, avatar_path FROM users WHERE avatar_status='pending' ORDER BY id DESC";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                try (ResultSet rs = ps.executeQuery()) {
                    System.out.println("Pending avatars:");
                    while (rs.next()) {
                        System.out.println("id="+rs.getInt("id")+" username="+rs.getString("username")+" path="+rs.getString("avatar_path"));
                    }
                }
            }
        }
    }
}
