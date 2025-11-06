package com.labequipment.dao;

import com.labequipment.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class SystemLogDAO {

    /**
     * 保存操作日志到 system_logs 表
     */
    public boolean saveLog(Integer userId, String action, String ipAddress, String userAgent) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        boolean result = false;

        String sql = "INSERT INTO system_logs (user_id, action, ip_address, user_agent) VALUES (?, ?, ?, ?)";

        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            if (userId != null) pstmt.setInt(1, userId); else pstmt.setNull(1, java.sql.Types.INTEGER);
            pstmt.setString(2, action);
            pstmt.setString(3, ipAddress);
            pstmt.setString(4, userAgent);

            result = pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt);
        }

        return result;
    }
}
