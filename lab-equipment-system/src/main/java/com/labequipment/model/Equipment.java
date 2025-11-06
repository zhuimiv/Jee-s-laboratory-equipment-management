package com.labequipment.model;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.Date;

public class Equipment {
    private int id;
    private String equipmentName;
    private String model;
    private String specification;
    private int categoryId;
    private BigDecimal price;
    private Date purchaseDate;
    private String manufacturer;
    private String serialNumber;
    private String status; // available, borrowed, maintenance, scraped
    private String location;
    private String description;
    private Timestamp createTime;
    private Timestamp updateTime;
    
    // 关联字段
    private String categoryName;
    
    // 构造函数
    public Equipment() {}
    
    // Getter和Setter方法
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public String getEquipmentName() {
        return equipmentName;
    }
    
    public void setEquipmentName(String equipmentName) {
        this.equipmentName = equipmentName;
    }
    
    public String getModel() {
        return model;
    }
    
    public void setModel(String model) {
        this.model = model;
    }
    
    public String getSpecification() {
        return specification;
    }
    
    public void setSpecification(String specification) {
        this.specification = specification;
    }
    
    public int getCategoryId() {
        return categoryId;
    }
    
    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }
    
    public BigDecimal getPrice() {
        return price;
    }
    
    public void setPrice(BigDecimal price) {
        this.price = price;
    }
    
    public Date getPurchaseDate() {
        return purchaseDate;
    }
    
    public void setPurchaseDate(Date purchaseDate) {
        this.purchaseDate = purchaseDate;
    }
    
    public String getManufacturer() {
        return manufacturer;
    }
    
    public void setManufacturer(String manufacturer) {
        this.manufacturer = manufacturer;
    }
    
    public String getSerialNumber() {
        return serialNumber;
    }
    
    public void setSerialNumber(String serialNumber) {
        this.serialNumber = serialNumber;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public String getLocation() {
        return location;
    }
    
    public void setLocation(String location) {
        this.location = location;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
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
    
    public String getCategoryName() {
        return categoryName;
    }
    
    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }
    
    // 获取状态显示名称
    public String getStatusDisplayName() {
        switch (status) {
            case "available":
                return "可用";
            case "borrowed":
                return "已借出";
            case "maintenance":
                return "维护中";
            case "scraped":
                return "已报废";
            default:
                return status;
        }
    }
    
    // 获取状态样式类
    public String getStatusClass() {
        switch (status) {
            case "available":
                return "success";
            case "borrowed":
                return "warning";
            case "maintenance":
                return "info";
            case "scraped":
                return "danger";
            default:
                return "secondary";
        }
    }
}