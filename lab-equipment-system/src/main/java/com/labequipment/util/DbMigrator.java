package com.labequipment.util;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.Statement;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 小工具：备份 users 表并执行给定的 SQL 迁移文件（例如 database/add_avatar_fields.sql）。
 * 用法（在项目根目录运行）：
 * mvn -DskipTests compile exec:java -Dexec.mainClass=com.labequipment.util.DbMigrator
 * 支持系统属性：
 * -DjdbcUrl -DdbUser -DdbPass -DsqlFile -DbackupDir
 */
public class DbMigrator {

    public static void main(String[] args) {
        String jdbcUrl = System.getProperty("jdbcUrl");
        String dbUser = System.getProperty("dbUser");
        String dbPass = System.getProperty("dbPass");
        String sqlFile = System.getProperty("sqlFile", "database/add_avatar_fields.sql");
        String backupDir = System.getProperty("backupDir", "C:/games/biley/luwebn/sc");

        try (Connection conn = createConnection(jdbcUrl, dbUser, dbPass)) {
            System.out.println("Connected to DB");

            // backup users table
            String ts = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
            String backupPath = backupDir + File.separator + "backup_users_" + ts + ".sql";
            System.out.println("Backing up users to: " + backupPath);
            backupUsers(conn, backupPath);
            System.out.println("Backup completed.");

            // read and execute sql file
            File f = new File(sqlFile);
            if (!f.exists()) {
                System.err.println("SQL file not found: " + sqlFile);
                System.exit(2);
            }

            List<String> statements = loadSqlStatements(f);
            System.out.println("Loaded " + statements.size() + " SQL statements from " + sqlFile);

            conn.setAutoCommit(false);
            try (Statement stmt = conn.createStatement()) {
                for (String s : statements) {
                    if (s == null || s.trim().isEmpty()) continue;
                    System.out.println("Executing: " + (s.length() > 120 ? s.substring(0, 120) + "..." : s));
                    stmt.execute(s);
                }
                conn.commit();
            } catch (Exception e) {
                System.err.println("Error executing migration: " + e.getMessage());
                e.printStackTrace();
                conn.rollback();
                System.exit(3);
            }

            System.out.println("Migration executed successfully.");

            // quick verification: show users table columns
            try (PreparedStatement ps = conn.prepareStatement("DESCRIBE users")) {
                try (ResultSet rs = ps.executeQuery()) {
                    System.out.println("users table columns:");
                    while (rs.next()) {
                        System.out.println(rs.getString(1) + "\t" + rs.getString(2));
                    }
                }
            }

        } catch (Exception e) {
            System.err.println("Fatal error: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }

    private static Connection createConnection(String jdbcUrl, String dbUser, String dbPass) throws Exception {
        if (jdbcUrl != null && dbUser != null) {
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
            } catch (ClassNotFoundException ignore) {}
            System.out.println("Using explicit JDBC: " + jdbcUrl + " user=" + dbUser);
            return java.sql.DriverManager.getConnection(jdbcUrl, dbUser, dbPass);
        }
        return DBUtil.getConnection();
    }

    private static void backupUsers(Connection conn, String backupPath) throws Exception {
        try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM users")) {
            try (ResultSet rs = ps.executeQuery()) {
                ResultSetMetaData md = rs.getMetaData();
                int cols = md.getColumnCount();
                try (PrintWriter out = new PrintWriter(new BufferedWriter(new FileWriter(backupPath)))) {
                    out.println("-- Backup of users table created by DbMigrator");
                    out.println("SET FOREIGN_KEY_CHECKS=0;\n");
                    while (rs.next()) {
                        StringBuilder colNames = new StringBuilder();
                        StringBuilder colVals = new StringBuilder();
                        for (int i = 1; i <= cols; i++) {
                            String name = md.getColumnName(i);
                            Object val = rs.getObject(i);
                            if (i > 1) {
                                colNames.append(", ");
                                colVals.append(", ");
                            }
                            colNames.append("`" + name + "`");
                            if (val == null) {
                                colVals.append("NULL");
                            } else {
                                String v = val.toString().replace("'", "''");
                                colVals.append("'" + v + "'");
                            }
                        }
                        out.println("INSERT INTO `users` (" + colNames.toString() + ") VALUES (" + colVals.toString() + ");");
                    }
                    out.println("\nSET FOREIGN_KEY_CHECKS=1;");
                }
            }
        }
    }

    private static List<String> loadSqlStatements(File f) throws Exception {
        List<String> stmts = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        try (BufferedReader r = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = r.readLine()) != null) {
                line = line.trim();
                if (line.startsWith("--") || line.startsWith("#") || line.isEmpty()) continue;
                cur.append(line).append(' ');
                if (line.endsWith(";")) {
                    String s = cur.toString();
                    // remove trailing semicolon
                    s = s.substring(0, s.lastIndexOf(';'));
                    stmts.add(s.trim());
                    cur.setLength(0);
                }
            }
            if (cur.length() > 0) {
                stmts.add(cur.toString().trim());
            }
        }
        return stmts;
    }
}
