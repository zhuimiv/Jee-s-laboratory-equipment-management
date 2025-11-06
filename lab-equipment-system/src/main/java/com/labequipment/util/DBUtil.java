package com.labequipment.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.naming.Context;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;

public class DBUtil {

    // JDBC 驱动
    private static final String DRIVER = "com.mysql.cj.jdbc.Driver";
    // JNDI 名称
    private static final String DATA_SOURCE_NAME = "java:comp/env/jdbc/labEquipmentDB";

    // 如果 JNDI 查找或 DataSource 获取连接失败，将缓存该状态以避免每次请求都重复尝试并污染日志
    private static volatile boolean JNDI_LOOKUP_FAILED = false;

    // 静态代码块只负责加载驱动与尝试显式注册
    static {
        try {
            Class.forName(DRIVER);
        } catch (ClassNotFoundException e) {
            System.err.println("数据库驱动加载失败 (Class.forName): " + e.getMessage());
        }

        try {
            try {
                java.sql.Driver drv = (java.sql.Driver) Class.forName(DRIVER).newInstance();
                java.sql.DriverManager.registerDriver(drv);
            } catch (Throwable t) {
                // 如果上面失败，不要阻塞启动；只是记录日志
                System.err.println("显式注册 JDBC 驱动失败（可忽略，如果已通过 Class.forName 注册）: " + t.getMessage());
            }
        } catch (Throwable ignore) {
            // 不影响启动
        }
    }

    /**
     * 获取数据库连接
     * 优先使用 JNDI 连接池（容器），如果不可用则回退到 DriverManager（实时读取系统属性/环境变量）
     */
    public static Connection getConnection() throws SQLException {
        // 尝试 JNDI（如果之前失败过则跳过）
        if (!JNDI_LOOKUP_FAILED) {
            try {
                Context ctx = new InitialContext();
                DataSource ds = (DataSource) ctx.lookup(DATA_SOURCE_NAME);
                if (ds != null) {
                    try {
                        return ds.getConnection();
                    } catch (SQLException ex) {
                        JNDI_LOOKUP_FAILED = true;
                        System.err.println("从 DataSource 获取连接失败，回退到 JDBC 直接连接：" + ex.getMessage());
                        System.err.println("提示：请检查 Tomcat 的 context.xml 中的 database 配置，或使用环境变量/JVM 参数覆盖。");
                    }
                }
            } catch (NamingException | RuntimeException e) {
                JNDI_LOOKUP_FAILED = true;
                System.err.println("尝试通过 JNDI 获取 DataSource 时发生异常，回退到 JDBC：" + e.getMessage());
            }
        }

        // 使用 DriverManager 直连：优先级 system property -> env var -> 默认
        String url = getConfigValue("jdbcUrl", "JDBC_URL", "jdbc:mysql://localhost:3306/lab_equipment_system?useUnicode=true&characterEncoding=UTF-8&serverTimezone=UTC");
        String user = getConfigValue("dbUser", "DB_USER", "root");
        String pass = getConfigValue("dbPass", "DB_PASS", "change_me");

        try {
            return DriverManager.getConnection(url, user, pass);
        } catch (SQLException ex) {
            String maskedPass = pass == null ? "" : (pass.length() <= 2 ? "**" : "**" + pass.substring(pass.length() - 2));
            System.err.println("从 DriverManager 获取连接失败。URL=" + url + ", USER=" + user + ", PASS=" + maskedPass + ", 异常=" + ex.getMessage());
            throw ex;
        }
    }

    /**
     * 关闭资源
     */
    public static void close(Connection conn, PreparedStatement pstmt, ResultSet rs) {
        try {
            if (rs != null) rs.close();
        } catch (SQLException e) { e.printStackTrace(); }
        try {
            if (pstmt != null) pstmt.close();
        } catch (SQLException e) { e.printStackTrace(); }
        try {
            if (conn != null) conn.close();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    /**
     * 关闭连接和语句
     */
    public static void close(Connection conn, PreparedStatement pstmt) {
        close(conn, pstmt, null);
    }

    /**
     * 测试数据库连接
     */
    public static boolean testConnection() {
        Connection conn = null;
        try {
            conn = getConnection();
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            System.err.println("数据库连接测试失败: " + e.getMessage());
            System.err.println("排查建议：请确认以下几点：\n- 数据库服务已启动并且网络可访问\n- JDBC_URL/DB_USER/DB_PASS 环境变量或 -D 系统属性已设置（优先级高于源码默认）\n- 如果使用 Tomcat JNDI，请确认部署后的 META-INF/context.xml 中的 username/password 是否为正确值\n");
            return false;
        } finally {
            if (conn != null) {
                try { conn.close(); } catch (SQLException e) { e.printStackTrace(); }
            }
        }
    }

    /**
     * 开启事务
     */
    public static void beginTransaction(Connection conn) throws SQLException {
        if (conn != null) conn.setAutoCommit(false);
    }

    /**
     * 提交事务
     */
    public static void commit(Connection conn) throws SQLException {
        if (conn != null) {
            conn.commit();
            conn.setAutoCommit(true);
        }
    }

    /**
     * 回滚事务
     */
    public static void rollback(Connection conn) {
        if (conn != null) {
            try {
                conn.rollback();
                conn.setAutoCommit(true);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * 获取配置信息：优先使用系统属性(propKey)，其次环境变量(envKey)，最后使用默认值(defaultVal)
     */
    private static String getConfigValue(String propKey, String envKey, String defaultVal) {
        String prop = System.getProperty(propKey);
        if (prop != null && !prop.isEmpty()) return prop;
        String env = System.getenv(envKey);
        if (env != null && !env.isEmpty()) return env;
        return defaultVal;
    }
}