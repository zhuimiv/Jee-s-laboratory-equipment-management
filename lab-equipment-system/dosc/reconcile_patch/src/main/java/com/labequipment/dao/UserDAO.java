package com.labequipment.dao;

import com.labequipment.model.User;
import com.labequipment.util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {
    
    /**
     * 根据用户名和密码查找用户
     */
    public User findByUsernameAndPassword(String username, String password) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        User user = null;
        
        String sql = "SELECT * FROM users WHERE username = ? AND password = ? AND status = 1";
        
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                user = mapResultSetToUser(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        
        return user;
    }
    
    /**
     * 根据ID查找用户
     */
    public User findById(int id) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        User user = null;
        
        String sql = "SELECT * FROM users WHERE id = ?";
        
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, id);
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                user = mapResultSetToUser(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        
        return user;
    }
    
    /**
     * 根据用户名查找用户
     */
    public User findByUsername(String username) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        User user = null;
        
        String sql = "SELECT * FROM users WHERE username = ?";
        
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, username);
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                user = mapResultSetToUser(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        
        return user;
    }

    /**
     * 根据昵称查找用户（用于注册时昵称唯一校验）
     */
    public User findByNickname(String nickname) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        User user = null;

        String sql = "SELECT * FROM users WHERE nickname = ?";

        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, nickname);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                user = mapResultSetToUser(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }

        return user;
    }
    
    /**
     * 获取所有用户
     */
    public List<User> findAll() {
        List<User> users = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        String sql = "SELECT * FROM users ORDER BY create_time DESC";
        
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                users.add(mapResultSetToUser(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        
        return users;
    }
    
    /**
     * 根据角色获取用户
     */
    public List<User> findByRole(String role) {
        List<User> users = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        String sql = "SELECT * FROM users WHERE role = ? ORDER BY create_time DESC";
        
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, role);
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                users.add(mapResultSetToUser(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        
        return users;
    }

    /**
     * 根据 avatar_status 获取用户（用于管理员审核）
     */
    public List<User> findByAvatarStatus(String status) {
        List<User> users = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        String sql = "SELECT * FROM users WHERE avatar_status = ? ORDER BY avatar_review_time DESC, create_time DESC";

        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, status);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                users.add(mapResultSetToUser(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }

        return users;
    }
    
    /**
     * 保存用户
     */
    public boolean save(User user) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        boolean result = false;
        
    String sql = "INSERT INTO users (username, password, real_name, role, email, phone, nickname, subscribe_announce, avatar_path, avatar_status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            pstmt.setString(1, user.getUsername());
            pstmt.setString(2, user.getPassword());
            pstmt.setString(3, user.getRealName());
            pstmt.setString(4, user.getRole());
            pstmt.setString(5, user.getEmail());
            pstmt.setString(6, user.getPhone());
            pstmt.setString(7, user.getNickname());
            pstmt.setInt(8, user.isSubscribeAnnouncements() ? 1 : 0);
            // avatar fields may be null
            pstmt.setString(9, user.getAvatarPath());
            pstmt.setString(10, user.getAvatarStatus());

            int affected = pstmt.executeUpdate();
            result = affected > 0;
            if (result) {
                try (ResultSet keys = pstmt.getGeneratedKeys()) {
                    if (keys.next()) {
                        user.setId(keys.getInt(1));
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt);
        }
        
        return result;
    }
    
    /**
     * 更新用户
     */
    public boolean update(User user) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        boolean result = false;
        
        String sql = "UPDATE users SET real_name = ?, role = ?, email = ?, phone = ?, status = ? WHERE id = ?";
        
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, user.getRealName());
            pstmt.setString(2, user.getRole());
            pstmt.setString(3, user.getEmail());
            pstmt.setString(4, user.getPhone());
            pstmt.setInt(5, user.getStatus());
            pstmt.setInt(6, user.getId());
            
            result = pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt);
        }
        
        return result;
    }
    
    /**
     * 更新密码
     */
    public boolean updatePassword(int userId, String newPassword) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        boolean result = false;
        
        String sql = "UPDATE users SET password = ? WHERE id = ?";
        
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, newPassword);
            pstmt.setInt(2, userId);
            
            result = pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt);
        }
        
        return result;
    }
    
    /**
     * 删除用户
     */
    public boolean delete(int id) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        boolean result = false;
        
        String sql = "DELETE FROM users WHERE id = ?";
        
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
     * 统计用户数量
     */
    public int count() {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        int count = 0;
        
        String sql = "SELECT COUNT(*) FROM users";
        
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
     * 将ResultSet映射为User对象
     */
    private User mapResultSetToUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getInt("id"));
        user.setUsername(rs.getString("username"));
        user.setPassword(rs.getString("password"));
        user.setRealName(rs.getString("real_name"));
        user.setRole(rs.getString("role"));
        user.setEmail(rs.getString("email"));
        user.setPhone(rs.getString("phone"));
        user.setStatus(rs.getInt("status"));
        user.setCreateTime(rs.getTimestamp("create_time"));
        user.setUpdateTime(rs.getTimestamp("update_time"));
        // 昵称
        try {
            user.setNickname(rs.getString("nickname"));
        } catch (SQLException ignore) {}
        // 是否接收系统公告
        try {
            int s = rs.getInt("subscribe_announce");
            if (!rs.wasNull()) user.setSubscribeAnnouncements(s == 1);
        } catch (SQLException ignore) {}
        // 头像相关字段（如果表中存在）
        try {
            user.setAvatarPath(rs.getString("avatar_path"));
        } catch (SQLException ignore) {}
        try {
            user.setAvatarStatus(rs.getString("avatar_status"));
        } catch (SQLException ignore) {}
        try {
            int reviewBy = rs.getInt("avatar_review_by");
            if (!rs.wasNull()) user.setAvatarReviewBy(reviewBy);
        } catch (SQLException ignore) {}
        try {
            user.setAvatarReviewTime(rs.getTimestamp("avatar_review_time"));
        } catch (SQLException ignore) {}
        return user;
    }

    /**
     * 更新用户头像路径并将头像状态设为 pending
     */
    public boolean updateAvatarPath(int userId, String avatarPath) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        boolean result = false;

        String sql = "UPDATE users SET avatar_path = ?, avatar_status = 'pending' WHERE id = ?";

        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, avatarPath);
            pstmt.setInt(2, userId);
            result = pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt);
        }

        return result;
    }

    /**
     * 管理员审核头像：approved/rejected
     */
    public boolean updateAvatarStatus(int userId, String status, Integer reviewBy) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        boolean result = false;

        String sql = "UPDATE users SET avatar_status = ?, avatar_review_by = ?, avatar_review_time = NOW() WHERE id = ?";

        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, status);
            if (reviewBy != null) pstmt.setInt(2, reviewBy); else pstmt.setNull(2, Types.INTEGER);
            pstmt.setInt(3, userId);
            result = pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt);
        }

        return result;
    }
}
