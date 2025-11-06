package com.labequipment.model;

import java.sql.Timestamp;
import java.util.Date;

public class BorrowRecord {
    private int id;
    private int equipmentId;
    private int userId;
    private Timestamp borrowDate;
    private Timestamp expectedReturnDate;
    private Timestamp actualReturnDate;
    private String status; // pending, approved, borrowed, returned, overdue
    private String purpose;
    private Integer approveAdminId;
    private Timestamp approveTime;
    private String returnCondition;
    private Timestamp createTime;
    
    // 关联字段
    private String equipmentName;
    private String userName;
    private String userRealName;
    private String approveAdminName;
    
    // 构造函数
    public BorrowRecord() {}
    
    // Getter和Setter方法
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public int getEquipmentId() {
        return equipmentId;
    }
    
    public void setEquipmentId(int equipmentId) {
        this.equipmentId = equipmentId;
    }
    
    public int getUserId() {
        return userId;
    }
    
    public void setUserId(int userId) {
        this.userId = userId;
    }
    
    public Timestamp getBorrowDate() {
        return borrowDate;
    }
    
    public void setBorrowDate(Timestamp borrowDate) {
        this.borrowDate = borrowDate;
    }
    
    public Timestamp getExpectedReturnDate() {
        return expectedReturnDate;
    }
    
    public void setExpectedReturnDate(Timestamp expectedReturnDate) {
        this.expectedReturnDate = expectedReturnDate;
    }
    
    public Timestamp getActualReturnDate() {
        return actualReturnDate;
    }
    
    public void setActualReturnDate(Timestamp actualReturnDate) {
        this.actualReturnDate = actualReturnDate;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public String getPurpose() {
        return purpose;
    }
    
    public void setPurpose(String purpose) {
        this.purpose = purpose;
    }
    
    public Integer getApproveAdminId() {
        return approveAdminId;
    }
    
    public void setApproveAdminId(Integer approveAdminId) {
        this.approveAdminId = approveAdminId;
    }
    
    public Timestamp getApproveTime() {
        return approveTime;
    }
    
    public void setApproveTime(Timestamp approveTime) {
        this.approveTime = approveTime;
    }
    
    public String getReturnCondition() {
        return returnCondition;
    }
    
    public void setReturnCondition(String returnCondition) {
        this.returnCondition = returnCondition;
    }
    
    public Timestamp getCreateTime() {
        return createTime;
    }
    
    public void setCreateTime(Timestamp createTime) {
        this.createTime = createTime;
    }
    
    public String getEquipmentName() {
        return equipmentName;
    }
    
    public void setEquipmentName(String equipmentName) {
        this.equipmentName = equipmentName;
    }
    
    public String getUserName() {
        return userName;
    }
    
    public void setUserName(String userName) {
        this.userName = userName;
    }
    
    public String getUserRealName() {
        return userRealName;
    }
    
    public void setUserRealName(String userRealName) {
        this.userRealName = userRealName;
    }
    
    public String getApproveAdminName() {
        return approveAdminName;
    }
    
    public void setApproveAdminName(String approveAdminName) {
        this.approveAdminName = approveAdminName;
    }
    
    // 获取状态显示名称
    public String getStatusDisplayName() {
        switch (status) {
            case "pending":
                return "待审批";
            case "approved":
                return "已批准";
            case "borrowed":
                return "已借出";
            case "returned":
                return "已归还";
            case "overdue":
                return "已逾期";
            default:
                return status;
        }
    }
    
    // 获取状态样式类
    public String getStatusClass() {
        switch (status) {
            case "pending":
                return "warning";
            case "approved":
                return "info";
            case "borrowed":
                return "primary";
            case "returned":
                return "success";
            case "overdue":
                return "danger";
            default:
                return "secondary";
        }
    }
    
    // 判断是否逾期
    public boolean isOverdue() {
        if ("returned".equals(status) || "overdue".equals(status)) {
            return false;
        }
        
        if (expectedReturnDate != null) {
            return new Date().after(expectedReturnDate);
        }
        return false;
    }
}