package com.labequipment.dao;

import com.labequipment.model.Equipment;
import com.labequipment.util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;

public class EquipmentDAO {
    
    /**
     * 根据ID查找设备
     */
    public Equipment findById(int id) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        Equipment equipment = null;
        
        String sql = "SELECT e.*, ec.category_name FROM equipment e " +
                     "LEFT JOIN equipment_categories ec ON e.category_id = ec.id " +
                     "WHERE e.id = ?";
        
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, id);
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                equipment = mapResultSetToEquipment(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        
        return equipment;
    }
    
    /**
     * 获取所有设备
     */
    public List<Equipment> findAll() {
        List<Equipment> equipmentList = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        String sql = "SELECT e.*, ec.category_name FROM equipment e " +
                     "LEFT JOIN equipment_categories ec ON e.category_id = ec.id " +
                     "ORDER BY e.create_time DESC";
        
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                equipmentList.add(mapResultSetToEquipment(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        
        return equipmentList;
    }
    
    /**
     * 根据状态获取设备
     */
    public List<Equipment> findByStatus(String status) {
        List<Equipment> equipmentList = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        String sql = "SELECT e.*, ec.category_name FROM equipment e " +
                     "LEFT JOIN equipment_categories ec ON e.category_id = ec.id " +
                     "WHERE e.status = ? ORDER BY e.create_time DESC";
        
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, status);
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                equipmentList.add(mapResultSetToEquipment(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        
        return equipmentList;
    }
    
    /**
     * 根据分类获取设备
     */
    public List<Equipment> findByCategory(int categoryId) {
        List<Equipment> equipmentList = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        String sql = "SELECT e.*, ec.category_name FROM equipment e " +
                     "LEFT JOIN equipment_categories ec ON e.category_id = ec.id " +
                     "WHERE e.category_id = ? ORDER BY e.create_time DESC";
        
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, categoryId);
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                equipmentList.add(mapResultSetToEquipment(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        
        return equipmentList;
    }
    
    /**
     * 搜索设备
     */
    public List<Equipment> search(String keyword) {
        List<Equipment> equipmentList = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        String sql = "SELECT e.*, ec.category_name FROM equipment e " +
                     "LEFT JOIN equipment_categories ec ON e.category_id = ec.id " +
                     "WHERE e.equipment_name LIKE ? OR e.model LIKE ? OR e.manufacturer LIKE ? " +
                     "ORDER BY e.create_time DESC";
        
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            String searchPattern = "%" + keyword + "%";
            pstmt.setString(1, searchPattern);
            pstmt.setString(2, searchPattern);
            pstmt.setString(3, searchPattern);
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                equipmentList.add(mapResultSetToEquipment(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        
        return equipmentList;
    }
    
    /**
     * 保存设备
     */
    public boolean save(Equipment equipment) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        boolean result = false;
        
        String sql = "INSERT INTO equipment (equipment_name, model, specification, category_id, " +
                     "price, purchase_date, manufacturer, serial_number, location, description, status) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, equipment.getEquipmentName());
            pstmt.setString(2, equipment.getModel());
            pstmt.setString(3, equipment.getSpecification());
            pstmt.setInt(4, equipment.getCategoryId());
            pstmt.setBigDecimal(5, equipment.getPrice());
            pstmt.setDate(6, new java.sql.Date(equipment.getPurchaseDate().getTime()));
            pstmt.setString(7, equipment.getManufacturer());
            pstmt.setString(8, equipment.getSerialNumber());
            pstmt.setString(9, equipment.getLocation());
            pstmt.setString(10, equipment.getDescription());
            pstmt.setString(11, equipment.getStatus() != null ? equipment.getStatus() : "available");
            
            result = pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt);
        }
        
        return result;
    }
    
    /**
     * 更新设备
     */
    public boolean update(Equipment equipment) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        boolean result = false;
        
        String sql = "UPDATE equipment SET equipment_name = ?, model = ?, specification = ?, " +
                     "category_id = ?, price = ?, purchase_date = ?, manufacturer = ?, " +
                     "serial_number = ?, location = ?, description = ?, status = ? WHERE id = ?";
        
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, equipment.getEquipmentName());
            pstmt.setString(2, equipment.getModel());
            pstmt.setString(3, equipment.getSpecification());
            pstmt.setInt(4, equipment.getCategoryId());
            pstmt.setBigDecimal(5, equipment.getPrice());
            pstmt.setDate(6, new java.sql.Date(equipment.getPurchaseDate().getTime()));
            pstmt.setString(7, equipment.getManufacturer());
            pstmt.setString(8, equipment.getSerialNumber());
            pstmt.setString(9, equipment.getLocation());
            pstmt.setString(10, equipment.getDescription());
            pstmt.setString(11, equipment.getStatus());
            pstmt.setInt(12, equipment.getId());
            
            result = pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt);
        }
        
        return result;
    }
    
    /**
     * 更新设备状态
     */
    public boolean updateStatus(int id, String status) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        boolean result = false;
        
        String sql = "UPDATE equipment SET status = ? WHERE id = ?";
        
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
     * 删除设备
     */
    public boolean delete(int id) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        boolean result = false;
        
        String sql = "DELETE FROM equipment WHERE id = ?";
        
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
     * 统计设备数量
     */
    public int count() {
        return countByCondition(null);
    }
    
    /**
     * 根据状态统计设备数量
     */
    public int countByStatus(String status) {
        return countByCondition("status = '" + status + "'");
    }

    /**
     * 根据分类名称统计设备数量
     */
    public int countByCategoryName(String categoryName) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        int count = 0;

        String sql = "SELECT COUNT(*) FROM equipment e LEFT JOIN equipment_categories ec ON e.category_id = ec.id WHERE ec.category_name = ?";

        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, categoryName);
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
     * 返回按分类顺序的名称->数量映射（保留插入顺序）。
     * 使用 LEFT JOIN 确保即便某分类下没有设备也返回 0（如果希望此行为，需要使用 COALESCE）。
     */
    public Map<String, Integer> getCategoryCounts() {
        Map<String, Integer> result = new LinkedHashMap<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        String sql = "SELECT ec.category_name, COUNT(e.id) AS cnt " +
                     "FROM equipment_categories ec " +
                     "LEFT JOIN equipment e ON e.category_id = ec.id " +
                     "GROUP BY ec.id, ec.category_name " +
                     "ORDER BY ec.id";

        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                String name = rs.getString("category_name");
                int cnt = rs.getInt("cnt");
                result.put(name != null ? name : "未分类", cnt);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }

        return result;
    }
    
    /**
     * 根据条件统计设备数量
     */
    private int countByCondition(String condition) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        int count = 0;
        
        String sql = "SELECT COUNT(*) FROM equipment";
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
     * 将ResultSet映射为Equipment对象
     */
    private Equipment mapResultSetToEquipment(ResultSet rs) throws SQLException {
        Equipment equipment = new Equipment();
        equipment.setId(rs.getInt("id"));
        equipment.setEquipmentName(rs.getString("equipment_name"));
        equipment.setModel(rs.getString("model"));
        equipment.setSpecification(rs.getString("specification"));
        equipment.setCategoryId(rs.getInt("category_id"));
        equipment.setPrice(rs.getBigDecimal("price"));
        equipment.setPurchaseDate(rs.getDate("purchase_date"));
        equipment.setManufacturer(rs.getString("manufacturer"));
        equipment.setSerialNumber(rs.getString("serial_number"));
        equipment.setStatus(rs.getString("status"));
        equipment.setLocation(rs.getString("location"));
        equipment.setDescription(rs.getString("description"));
        equipment.setCreateTime(rs.getTimestamp("create_time"));
        equipment.setUpdateTime(rs.getTimestamp("update_time"));
        
        // 设置关联字段
        equipment.setCategoryName(rs.getString("category_name"));
        
        return equipment;
    }
}