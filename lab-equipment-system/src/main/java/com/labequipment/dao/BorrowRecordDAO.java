package com.labequipment.dao;

import com.labequipment.model.BorrowRecord;
import com.labequipment.util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BorrowRecordDAO {
    
    /**
     * 根据ID查找借用记录
     */
    public BorrowRecord findById(int id) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        BorrowRecord record = null;
        
        String sql = "SELECT br.*, e.equipment_name, u.username, u.real_name, au.real_name as approve_admin_name " +
                     "FROM borrow_records br " +
                     "LEFT JOIN equipment e ON br.equipment_id = e.id " +
                     "LEFT JOIN users u ON br.user_id = u.id " +
                     "LEFT JOIN users au ON br.approve_admin_id = au.id " +
                     "WHERE br.id = ?";
        
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, id);
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                record = mapResultSetToBorrowRecord(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        
        return record;
    }

    /**
     * 批量将逾期的借用记录标记为 overdue（status = 'overdue'）
     * 条件：当前状态为 'borrowed' 并且 expected_return_date < NOW()
     */
    public int markOverdue() {
        Connection conn = null;
        PreparedStatement pstmt = null;
        int updated = 0;

        String sql = "UPDATE borrow_records SET status = 'overdue' WHERE status = 'borrowed' AND expected_return_date < NOW()";

        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            updated = pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt);
        }

        return updated;
    }
    
    /**
     * 获取所有借用记录
     */
    public List<BorrowRecord> findAll() {
        List<BorrowRecord> records = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        String sql = "SELECT br.*, e.equipment_name, u.username, u.real_name, au.real_name as approve_admin_name " +
                     "FROM borrow_records br " +
                     "LEFT JOIN equipment e ON br.equipment_id = e.id " +
                     "LEFT JOIN users u ON br.user_id = u.id " +
                     "LEFT JOIN users au ON br.approve_admin_id = au.id " +
                     "ORDER BY br.create_time DESC";
        
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                records.add(mapResultSetToBorrowRecord(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        
        return records;
    }
    
    /**
     * 根据用户ID获取借用记录
     */
    public List<BorrowRecord> findByUserId(int userId) {
        List<BorrowRecord> records = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        String sql = "SELECT br.*, e.equipment_name, u.username, u.real_name, au.real_name as approve_admin_name " +
                     "FROM borrow_records br " +
                     "LEFT JOIN equipment e ON br.equipment_id = e.id " +
                     "LEFT JOIN users u ON br.user_id = u.id " +
                     "LEFT JOIN users au ON br.approve_admin_id = au.id " +
                     "WHERE br.user_id = ? ORDER BY br.create_time DESC";
        
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, userId);
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                records.add(mapResultSetToBorrowRecord(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        
        return records;
    }
    
    /**
     * 根据设备ID获取借用记录
     */
    public List<BorrowRecord> findByEquipmentId(int equipmentId) {
        List<BorrowRecord> records = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        String sql = "SELECT br.*, e.equipment_name, u.username, u.real_name, au.real_name as approve_admin_name " +
                     "FROM borrow_records br " +
                     "LEFT JOIN equipment e ON br.equipment_id = e.id " +
                     "LEFT JOIN users u ON br.user_id = u.id " +
                     "LEFT JOIN users au ON br.approve_admin_id = au.id " +
                     "WHERE br.equipment_id = ? ORDER BY br.create_time DESC";
        
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, equipmentId);
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                records.add(mapResultSetToBorrowRecord(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        
        return records;
    }
    
    /**
     * 根据状态获取借用记录
     */
    public List<BorrowRecord> findByStatus(String status) {
        List<BorrowRecord> records = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        String sql = "SELECT br.*, e.equipment_name, u.username, u.real_name, au.real_name as approve_admin_name " +
                     "FROM borrow_records br " +
                     "LEFT JOIN equipment e ON br.equipment_id = e.id " +
                     "LEFT JOIN users u ON br.user_id = u.id " +
                     "LEFT JOIN users au ON br.approve_admin_id = au.id " +
                     "WHERE br.status = ? ORDER BY br.create_time DESC";
        
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, status);
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                records.add(mapResultSetToBorrowRecord(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        
        return records;
    }
    
    /**
     * 保存借用记录
     */
    public boolean save(BorrowRecord record) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        boolean result = false;
        
        String sql = "INSERT INTO borrow_records (equipment_id, user_id, borrow_date, " +
                     "expected_return_date, status, purpose) VALUES (?, ?, ?, ?, ?, ?)";
        
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, record.getEquipmentId());
            pstmt.setInt(2, record.getUserId());
            pstmt.setTimestamp(3, record.getBorrowDate());
            pstmt.setTimestamp(4, record.getExpectedReturnDate());
            pstmt.setString(5, record.getStatus() != null ? record.getStatus() : "pending");
            pstmt.setString(6, record.getPurpose());
            
            result = pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt);
        }
        
        return result;
    }
    
    /**
     * 更新借用记录
     */
    public boolean update(BorrowRecord record) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        boolean result = false;
        
        String sql = "UPDATE borrow_records SET borrow_date = ?, expected_return_date = ?, " +
                     "actual_return_date = ?, status = ?, purpose = ?, return_condition = ? WHERE id = ?";
        
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setTimestamp(1, record.getBorrowDate());
            pstmt.setTimestamp(2, record.getExpectedReturnDate());
            pstmt.setTimestamp(3, record.getActualReturnDate());
            pstmt.setString(4, record.getStatus());
            pstmt.setString(5, record.getPurpose());
            pstmt.setString(6, record.getReturnCondition());
            pstmt.setInt(7, record.getId());
            
            result = pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt);
        }
        
        return result;
    }
    
    /**
     * 审批借用申请
     */
    public boolean approve(int id, int adminId, boolean approved) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        boolean result = false;
        
        String sql = "UPDATE borrow_records SET status = ?, approve_admin_id = ?, approve_time = ? WHERE id = ?";
        
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, approved ? "approved" : "rejected");
            pstmt.setInt(2, adminId);
            pstmt.setTimestamp(3, new Timestamp(System.currentTimeMillis()));
            pstmt.setInt(4, id);
            
            result = pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt);
        }
        
        return result;
    }
    
    /**
     * 更新借用状态
     */
    public boolean updateStatus(int id, String status) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        boolean result = false;
        
        String sql = "UPDATE borrow_records SET status = ? WHERE id = ?";
        
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, status);
            pstmt.setInt(2, id);
            
            result = pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt);
        }
        
        return result;
    }
    
    /**
     * 归还设备
     */
    public boolean returnEquipment(int id, String condition) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        boolean result = false;
        
        String sql = "UPDATE borrow_records SET status = 'returned', actual_return_date = ?, return_condition = ? WHERE id = ?";
        
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setTimestamp(1, new Timestamp(System.currentTimeMillis()));
            pstmt.setString(2, condition);
            pstmt.setInt(3, id);
            
            result = pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt);
        }
        
        return result;
    }
    
    /**
     * 删除借用记录
     */
    public boolean delete(int id) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        boolean result = false;
        
        String sql = "DELETE FROM borrow_records WHERE id = ?";
        
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, id);
            
            result = pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt);
        }
        
        return result;
    }
    
    /**
     * 统计借用记录数量
     */
    public int count() {
        return countByCondition(null);
    }

    /**
     * 根据用户ID统计借用记录数量
     */
    public int countByUserId(int userId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        int count = 0;

        String sql = "SELECT COUNT(*) FROM borrow_records WHERE user_id = ?";
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, userId);
            rs = pstmt.executeQuery();
            if (rs.next()) {
                count = rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }

        return count;
    }
    
    /**
     * 根据状态统计借用记录数量
     */
    public int countByStatus(String status) {
        return countByCondition("status = '" + status + "'");
    }
    
    /**
     * 根据条件统计借用记录数量
     */
    private int countByCondition(String condition) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        int count = 0;
        
        String sql = "SELECT COUNT(*) FROM borrow_records";
        if (condition != null && !condition.isEmpty()) {
            sql += " WHERE " + condition;
        }
        
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                count = rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        
        return count;
    }
    
    /**
     * 将ResultSet映射为BorrowRecord对象
     */
    private BorrowRecord mapResultSetToBorrowRecord(ResultSet rs) throws SQLException {
        BorrowRecord record = new BorrowRecord();
        record.setId(rs.getInt("id"));
        record.setEquipmentId(rs.getInt("equipment_id"));
        record.setUserId(rs.getInt("user_id"));
        record.setBorrowDate(rs.getTimestamp("borrow_date"));
        record.setExpectedReturnDate(rs.getTimestamp("expected_return_date"));
        record.setActualReturnDate(rs.getTimestamp("actual_return_date"));
        record.setStatus(rs.getString("status"));
        record.setPurpose(rs.getString("purpose"));
        
        int approveAdminId = rs.getInt("approve_admin_id");
        record.setApproveAdminId(rs.wasNull() ? null : approveAdminId);
        
        record.setApproveTime(rs.getTimestamp("approve_time"));
        record.setReturnCondition(rs.getString("return_condition"));
        record.setCreateTime(rs.getTimestamp("create_time"));
        
        // 设置关联字段
        record.setEquipmentName(rs.getString("equipment_name"));
        record.setUserName(rs.getString("username"));
        record.setUserRealName(rs.getString("real_name"));
        record.setApproveAdminName(rs.getString("approve_admin_name"));
        
        return record;
    }
}