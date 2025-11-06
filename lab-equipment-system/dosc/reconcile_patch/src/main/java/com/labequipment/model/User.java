package com.labequipment.model;

import java.sql.Timestamp;

public class User {
    private int id;
    private String username;
    private String password;
    private String realName;
    private String role; // admin, teacher, student
    private String email;
    private String phone;
    private int status;
    private Timestamp createTime;
    private Timestamp updateTime;
    // 昵称
    private String nickname;
    // 是否接收系统公告
    private boolean subscribeAnnouncements = true;
    // 头像相关
    private String avatarPath;
    private String avatarStatus; // pending, approved, rejected
    private Integer avatarReviewBy;
    private Timestamp avatarReviewTime;
    
    // 构造函数
    public User() {}
    
    public User(String username, String password, String realName, String role) {
        this.username = username;
        this.password = password;
        this.realName = realName;
        this.role = role;
    }
    
    // Getter和Setter方法
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    public String getPassword() {
        return password;
    }
    
    public void setPassword(String password) {
        this.password = password;
    }
    
    public String getRealName() {
        return realName;
    }
    
    public void setRealName(String realName) {
        this.realName = realName;
    }
    
    public String getRole() {
        return role;
    }
    
    public void setRole(String role) {
        this.role = role;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public String getPhone() {
        return phone;
    }
    
    public void setPhone(String phone) {
        this.phone = phone;
    }
    
    public int getStatus() {
        return status;
    }
    
    public void setStatus(int status) {
        this.status = status;
    }
    
    public Timestamp getCreateTime() {
        return createTime;
    }
    
    public void setCreateTime(Timestamp createTime) {
        this.createTime = createTime;
    }
    
    public Timestamp getUpdateTime() {
        return updateTime;
    }
    
    public void setUpdateTime(Timestamp updateTime) {
        this.updateTime = updateTime;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public boolean isSubscribeAnnouncements() {
        return subscribeAnnouncements;
    }

    public void setSubscribeAnnouncements(boolean subscribeAnnouncements) {
        this.subscribeAnnouncements = subscribeAnnouncements;
    }

    public String getAvatarPath() {
        return avatarPath;
    }

    public void setAvatarPath(String avatarPath) {
        this.avatarPath = avatarPath;
    }

    public String getAvatarStatus() {
        return avatarStatus;
    }

    public void setAvatarStatus(String avatarStatus) {
        this.avatarStatus = avatarStatus;
    }

    public Integer getAvatarReviewBy() {
        return avatarReviewBy;
    }

    public void setAvatarReviewBy(Integer avatarReviewBy) {
        this.avatarReviewBy = avatarReviewBy;
    }

    public Timestamp getAvatarReviewTime() {
        return avatarReviewTime;
    }

    public void setAvatarReviewTime(Timestamp avatarReviewTime) {
        this.avatarReviewTime = avatarReviewTime;
    }
    
    // 获取角色显示名称
    public String getRoleDisplayName() {
        switch (role) {
            case "admin":
                return "系统管理员";
            case "teacher":
                return "教师";
            case "student":
                return "学生";
            default:
                return role;
        }
    }
    
    // 获取状态显示名称
    public String getStatusDisplayName() {
        return status == 1 ? "正常" : "禁用";
    }
}
