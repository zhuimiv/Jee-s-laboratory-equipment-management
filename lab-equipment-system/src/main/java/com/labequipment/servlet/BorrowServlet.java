package com.labequipment.servlet;

import com.labequipment.dao.BorrowRecordDAO;
import com.labequipment.dao.EquipmentDAO;
import com.labequipment.model.BorrowRecord;
import com.labequipment.model.Equipment;
import com.labequipment.model.User;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class BorrowServlet extends HttpServlet {
    
    private BorrowRecordDAO borrowRecordDAO = new BorrowRecordDAO();
    private EquipmentDAO equipmentDAO = new EquipmentDAO();
    private SimpleDateFormat dateTimeFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm");
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String action = request.getPathInfo();
        if (action == null) {
            action = "/list";
        }
        
        switch (action) {
            case "/list":
                listBorrowRecords(request, response);
                break;
            case "/view":
                viewBorrowRecord(request, response);
                break;
            case "/add":
                showAddForm(request, response);
                break;
            case "/approve":
                approveBorrow(request, response);
                break;
            case "/return":
                returnEquipment(request, response);
                break;
            case "/myRecords":
                myBorrowRecords(request, response);
                break;
            default:
                listBorrowRecords(request, response);
        }
    }
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String action = request.getPathInfo();
        if (action == null) {
            action = "/list";
        }
        
        switch (action) {
            case "/add":
                addBorrowRecord(request, response);
                break;
            default:
                listBorrowRecords(request, response);
        }
    }
    
    /**
     * 列出所有借用记录
     */
    private void listBorrowRecords(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String status = request.getParameter("status");
        List<BorrowRecord> borrowRecords;
        
        if (status != null && !status.isEmpty()) {
            borrowRecords = borrowRecordDAO.findByStatus(status);
        } else {
            borrowRecords = borrowRecordDAO.findAll();
        }
        
        request.setAttribute("borrowRecords", borrowRecords);
        request.setAttribute("totalCount", borrowRecords.size());
        
        User user = getCurrentUser(request);
        String targetPage = getTargetPage(user, "borrow_list.jsp");
        request.getRequestDispatcher(targetPage).forward(request, response);
    }
    
    /**
     * 查看我的借用记录
     */
    private void myBorrowRecords(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        User user = getCurrentUser(request);
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }
        
        List<BorrowRecord> borrowRecords = borrowRecordDAO.findByUserId(user.getId());
        request.setAttribute("borrowRecords", borrowRecords);
        request.setAttribute("totalCount", borrowRecords.size());
        
        String targetPage = getTargetPage(user, "my_borrow.jsp");
        request.getRequestDispatcher(targetPage).forward(request, response);
    }
    
    /**
     * 查看借用记录详情
     */
    private void viewBorrowRecord(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        int id = Integer.parseInt(request.getParameter("id"));
        BorrowRecord record = borrowRecordDAO.findById(id);
        
        if (record == null) {
            request.setAttribute("error", "借用记录不存在");
            listBorrowRecords(request, response);
            return;
        }
        
        request.setAttribute("borrowRecord", record);
        
        User user = getCurrentUser(request);
        String targetPage = getTargetPage(user, "borrow_view.jsp");
        request.getRequestDispatcher(targetPage).forward(request, response);
    }
    
    /**
     * 显示添加借用记录表单
     */
    private void showAddForm(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        User user = getCurrentUser(request);
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }
        
        // 获取可用设备列表
        List<Equipment> availableEquipment = equipmentDAO.findByStatus("available");
        request.setAttribute("availableEquipment", availableEquipment);
        
        String targetPage = getTargetPage(user, "borrow_add.jsp");
        request.getRequestDispatcher(targetPage).forward(request, response);
    }
    
    /**
     * 添加借用记录
     */
    private void addBorrowRecord(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        User user = getCurrentUser(request);
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }
        
        try {
            BorrowRecord record = parseBorrowRecordFromRequest(request);
            record.setUserId(user.getId());
            record.setStatus("pending"); // 默认待审批状态
            
            // 检查设备是否可用
            Equipment equipment = equipmentDAO.findById(record.getEquipmentId());
            if (equipment == null || !"available".equals(equipment.getStatus())) {
                request.setAttribute("error", "设备不可用或不存在");
                showAddForm(request, response);
                return;
            }
            
            if (borrowRecordDAO.save(record)) {
                // 更新设备状态为已借出
                equipmentDAO.updateStatus(record.getEquipmentId(), "borrowed");
                
                request.setAttribute("success", "借用申请提交成功，等待管理员审批");
                response.sendRedirect(request.getContextPath() + "/borrow/myRecords");
            } else {
                request.setAttribute("error", "借用申请提交失败");
                showAddForm(request, response);
            }
        } catch (Exception e) {
            request.setAttribute("error", "参数格式错误: " + e.getMessage());
            showAddForm(request, response);
        }
    }
    
    /**
     * 审批借用申请
     */
    private void approveBorrow(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        User user = getCurrentUser(request);
        if (user == null || !"admin".equals(user.getRole())) {
            request.setAttribute("error", "只有管理员可以审批借用申请");
            listBorrowRecords(request, response);
            return;
        }
        
        int id = Integer.parseInt(request.getParameter("id"));
        boolean approved = Boolean.parseBoolean(request.getParameter("approved"));
        
        if (borrowRecordDAO.approve(id, user.getId(), approved)) {
            request.setAttribute("success", "借用申请" + (approved ? "已批准" : "已拒绝"));
        } else {
            request.setAttribute("error", "审批操作失败");
        }
        
        response.sendRedirect(request.getContextPath() + "/borrow/list");
    }
    
    /**
     * 归还设备
     */
    private void returnEquipment(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        User user = getCurrentUser(request);
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }
        
        int id = Integer.parseInt(request.getParameter("id"));
        String condition = request.getParameter("condition");
        
        // 检查是否是该用户的借用记录或是管理员
        BorrowRecord record = borrowRecordDAO.findById(id);
        if (record == null) {
            request.setAttribute("error", "借用记录不存在");
            listBorrowRecords(request, response);
            return;
        }
        
        if (!"admin".equals(user.getRole()) && record.getUserId() != user.getId()) {
            request.setAttribute("error", "只能归还自己的借用设备");
            listBorrowRecords(request, response);
            return;
        }
        
        if (borrowRecordDAO.returnEquipment(id, condition)) {
            // 更新设备状态为可用
            equipmentDAO.updateStatus(record.getEquipmentId(), "available");
            
            request.setAttribute("success", "设备归还成功");
        } else {
            request.setAttribute("error", "设备归还失败");
        }
        
        if ("admin".equals(user.getRole())) {
            response.sendRedirect(request.getContextPath() + "/borrow/list");
        } else {
            response.sendRedirect(request.getContextPath() + "/borrow/myRecords");
        }
    }
    
    /**
     * 从请求中解析借用记录信息
     */
    private BorrowRecord parseBorrowRecordFromRequest(HttpServletRequest request) throws Exception {
        BorrowRecord record = new BorrowRecord();
        
        record.setEquipmentId(Integer.parseInt(request.getParameter("equipmentId")));
        record.setPurpose(request.getParameter("purpose"));
        
        // 解析日期时间
        String borrowDateStr = request.getParameter("borrowDate");
        String returnDateStr = request.getParameter("expectedReturnDate");
        
        if (borrowDateStr != null && !borrowDateStr.isEmpty()) {
            Date borrowDate = dateTimeFormat.parse(borrowDateStr);
            record.setBorrowDate(new Timestamp(borrowDate.getTime()));
        } else {
            record.setBorrowDate(new Timestamp(System.currentTimeMillis()));
        }
        
        if (returnDateStr != null && !returnDateStr.isEmpty()) {
            Date returnDate = dateTimeFormat.parse(returnDateStr);
            record.setExpectedReturnDate(new Timestamp(returnDate.getTime()));
        }
        
        return record;
    }
    
    /**
     * 获取当前登录用户
     */
    private User getCurrentUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            return (User) session.getAttribute("user");
        }
        return null;
    }
    
    /**
     * 根据用户角色获取目标页面路径
     */
    private String getTargetPage(User user, String pageName) {
        if (user == null) {
            return "/login.jsp";
        }
        // 首先尝试角色专属的 JSP
        String role = user.getRole();
        String candidate = "/WEB-INF/jsp/" + role + "/" + pageName;
        try {
            if (getServletContext().getResource(candidate) != null) {
                return candidate;
            }
        } catch (Exception e) {
            // 忽略，继续回退
        }

        // 回退到管理员视图（如果存在）
        String adminCandidate = "/WEB-INF/jsp/admin/" + pageName;
        try {
            if (getServletContext().getResource(adminCandidate) != null) {
                return adminCandidate;
            }
        } catch (Exception e) {
            // 忽略
        }

        // 最后仍返回角色路径（让容器处理 404），通常不会到这里
        return candidate;
    }
}