package com.labequipment.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;


/**
 * 小工具：在没有 mysql 客户端的环境下，通过 JDBC 直接在本地数据库执行一次性更新。
 * 用法（在项目根目录运行）：
 * mvn -DskipTests compile exec:java -Dexec.mainClass=com.labequipment.util.DbPatcher
 */
public class DbPatcher {

    public static void main(String[] args) {
        String hash = "e10adc3949ba59abbe56e057f20f883e"; // MD5('123456')
        String[] users = {"admin", "teacher1", "teacher2", "student1", "student2"};
        // 支持通过系统属性传入 JDBC 连接信息：
        // -DjdbcUrl=jdbc:mysql://... -DdbUser=root -DdbPass=xxxxx
        String jdbcUrl = System.getProperty("jdbcUrl");
        String dbUser = System.getProperty("dbUser");
        String dbPass = System.getProperty("dbPass");

        try (Connection conn = createConnection(jdbcUrl, dbUser, dbPass)) {
            conn.setAutoCommit(false);

            String updateSql = "UPDATE users SET password = ? WHERE username = ?";
            try (PreparedStatement upd = conn.prepareStatement(updateSql)) {
                for (String u : users) {
                    upd.setString(1, hash);
                    upd.setString(2, u);
                    int affected = upd.executeUpdate();
                    System.out.println("Updated user='" + u + "' affected=" + affected);
                }
            }

            System.out.println("\nCurrent users after update:");
            String selectSql = "SELECT id, username, password, status FROM users WHERE username IN ('admin','teacher1','teacher2','student1','student2')";
            try (PreparedStatement sel = conn.prepareStatement(selectSql); ResultSet rs = sel.executeQuery()) {
                while (rs.next()) {
                    System.out.println(String.format("id=%d, username=%s, password=%s, status=%d",
                            rs.getInt("id"), rs.getString("username"), rs.getString("password"), rs.getInt("status")));
                }
            }

            conn.commit();

        } catch (Exception e) {
            System.err.println("执行更新时出错: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }

        System.out.println("Done.");
    }

    private static Connection createConnection(String jdbcUrl, String dbUser, String dbPass) throws Exception {
        if (jdbcUrl != null && dbUser != null) {
            // 使用显式提供的凭据连接
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
            } catch (ClassNotFoundException e) {
                // 忽略，DBUtil 也会尝试加载驱动
            }
            System.out.println("使用系统属性提供的 JDBC 连接：" + jdbcUrl + " user=" + dbUser);
            return DriverManager.getConnection(jdbcUrl, dbUser, dbPass);
        }

        // 回退到 DBUtil（使用 web.xml / 环境配置或内置默认）
        return DBUtil.getConnection();
    }
}
