package com.labequipment.servlet;

import com.labequipment.dao.EquipmentDAO;
import com.labequipment.model.Equipment;
import com.labequipment.model.User;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.List;

public class EquipmentServlet extends HttpServlet {
    
    private EquipmentDAO equipmentDAO = new EquipmentDAO();
    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String action = request.getPathInfo();
        if (action == null) {
            action = "/list";
        }
        
        switch (action) {
            case "/list":
                listEquipment(request, response);
                break;
            case "/view":
                viewEquipment(request, response);
                break;
            case "/add":
                showAddForm(request, response);
                break;
            case "/edit":
                showEditForm(request, response);
                break;
            case "/delete":
                deleteEquipment(request, response);
                break;
            case "/search":
                searchEquipment(request, response);
                break;
            default:
                listEquipment(request, response);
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
                addEquipment(request, response);
                break;
            case "/edit":
                editEquipment(request, response);
                break;
            case "/updateStatus":
                updateStatus(request, response);
                break;
            default:
                listEquipment(request, response);
        }
    }
    
    /**
     * 列出所有设备
     */
    private void listEquipment(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String status = request.getParameter("status");
        List<Equipment> equipmentList;
        
        if (status != null && !status.isEmpty()) {
            equipmentList = equipmentDAO.findByStatus(status);
        } else {
            equipmentList = equipmentDAO.findAll();
        }
        
        request.setAttribute("equipmentList", equipmentList);
        request.setAttribute("totalCount", equipmentList.size());
        
        // 根据用户角色转发到不同的页面
        User user = getCurrentUser(request);
        String targetPage = getTargetPage(user, "equipment_list.jsp");
        request.getRequestDispatcher(targetPage).forward(request, response);
    }
    
    /**
     * 查看设备详情
     */
    private void viewEquipment(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        int id = Integer.parseInt(request.getParameter("id"));
        Equipment equipment = equipmentDAO.findById(id);
        
        if (equipment == null) {
            request.setAttribute("error", "设备不存在");
            listEquipment(request, response);
            return;
        }
        
        request.setAttribute("equipment", equipment);
        
        User user = getCurrentUser(request);
        String targetPage = getTargetPage(user, "equipment_view.jsp");
        request.getRequestDispatcher(targetPage).forward(request, response);
    }
    
    /**
     * 显示添加设备表单
     */
    private void showAddForm(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        User user = getCurrentUser(request);
        if (!"admin".equals(user.getRole())) {
            request.setAttribute("error", "只有管理员可以添加设备");
            listEquipment(request, response);
            return;
        }
        
        String targetPage = getTargetPage(user, "equipment_add.jsp");
        request.getRequestDispatcher(targetPage).forward(request, response);
    }
    
    /**
     * 显示编辑设备表单
     */
    private void showEditForm(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        User user = getCurrentUser(request);
        if (!"admin".equals(user.getRole())) {
            request.setAttribute("error", "只有管理员可以编辑设备");
            listEquipment(request, response);
            return;
        }
        
        int id = Integer.parseInt(request.getParameter("id"));
        Equipment equipment = equipmentDAO.findById(id);
        
        if (equipment == null) {
            request.setAttribute("error", "设备不存在");
            listEquipment(request, response);
            return;
        }
        
        request.setAttribute("equipment", equipment);
        String targetPage = getTargetPage(user, "equipment_edit.jsp");
        request.getRequestDispatcher(targetPage).forward(request, response);
    }
    
    /**
     * 添加设备
     */
    private void addEquipment(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        User user = getCurrentUser(request);
        if (!"admin".equals(user.getRole())) {
            request.setAttribute("error", "只有管理员可以添加设备");
            listEquipment(request, response);
            return;
        }
        
        try {
            Equipment equipment = parseEquipmentFromRequest(request);
            equipment.setStatus("available");
            
            if (equipmentDAO.save(equipment)) {
                request.setAttribute("success", "设备添加成功");
                response.sendRedirect(request.getContextPath() + "/equipment/list");
            } else {
                request.setAttribute("error", "设备添加失败");
                request.setAttribute("equipment", equipment);
                String targetPage = getTargetPage(user, "equipment_add.jsp");
                request.getRequestDispatcher(targetPage).forward(request, response);
            }
        } catch (Exception e) {
            request.setAttribute("error", "参数格式错误: " + e.getMessage());
            String targetPage = getTargetPage(user, "equipment_add.jsp");
            request.getRequestDispatcher(targetPage).forward(request, response);
        }
    }
    
    /**
     * 编辑设备
     */
    private void editEquipment(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        User user = getCurrentUser(request);
        if (!"admin".equals(user.getRole())) {
            request.setAttribute("error", "只有管理员可以编辑设备");
            listEquipment(request, response);
            return;
        }
        
        try {
            int id = Integer.parseInt(request.getParameter("id"));
            Equipment equipment = parseEquipmentFromRequest(request);
            equipment.setId(id);
            
            if (equipmentDAO.update(equipment)) {
                request.setAttribute("success", "设备更新成功");
                response.sendRedirect(request.getContextPath() + "/equipment/list");
            } else {
                request.setAttribute("error", "设备更新失败");
                request.setAttribute("equipment", equipment);
                String targetPage = getTargetPage(user, "equipment_edit.jsp");
                request.getRequestDispatcher(targetPage).forward(request, response);
            }
        } catch (Exception e) {
            request.setAttribute("error", "参数格式错误: " + e.getMessage());
            String targetPage = getTargetPage(user, "equipment_edit.jsp");
            request.getRequestDispatcher(targetPage).forward(request, response);
        }
    }
    
    /**
     * 删除设备
     */
    private void deleteEquipment(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        User user = getCurrentUser(request);
        if (!"admin".equals(user.getRole())) {
            request.setAttribute("error", "只有管理员可以删除设备");
            listEquipment(request, response);
            return;
        }
        
        int id = Integer.parseInt(request.getParameter("id"));
        
        if (equipmentDAO.delete(id)) {
            request.setAttribute("success", "设备删除成功");
        } else {
            request.setAttribute("error", "设备删除失败");
        }
        
        response.sendRedirect(request.getContextPath() + "/equipment/list");
    }
    
    /**
     * 搜索设备
     */
    private void searchEquipment(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String keyword = request.getParameter("keyword");
        
        if (keyword == null || keyword.trim().isEmpty()) {
            listEquipment(request, response);
            return;
        }
        
        List<Equipment> equipmentList = equipmentDAO.search(keyword.trim());
        request.setAttribute("equipmentList", equipmentList);
        request.setAttribute("keyword", keyword);
        request.setAttribute("totalCount", equipmentList.size());
        
        User user = getCurrentUser(request);
        String targetPage = getTargetPage(user, "equipment_list.jsp");
        request.getRequestDispatcher(targetPage).forward(request, response);
    }
    
    /**
     * 更新设备状态
     */
    private void updateStatus(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        User user = getCurrentUser(request);
        if (!"admin".equals(user.getRole())) {
            request.setAttribute("error", "只有管理员可以更新设备状态");
            listEquipment(request, response);
            return;
        }
        
        int id = Integer.parseInt(request.getParameter("id"));
        String status = request.getParameter("status");
        
        if (equipmentDAO.updateStatus(id, status)) {
            request.setAttribute("success", "设备状态更新成功");
        } else {
            request.setAttribute("error", "设备状态更新失败");
        }
        
        response.sendRedirect(request.getContextPath() + "/equipment/list");
    }
    
    /**
     * 从请求中解析设备信息
     */
    private Equipment parseEquipmentFromRequest(HttpServletRequest request) throws Exception {
        Equipment equipment = new Equipment();
        
        equipment.setEquipmentName(request.getParameter("equipmentName"));
        equipment.setModel(request.getParameter("model"));
        equipment.setSpecification(request.getParameter("specification"));
        equipment.setCategoryId(Integer.parseInt(request.getParameter("categoryId")));
        equipment.setPrice(new BigDecimal(request.getParameter("price")));
        equipment.setPurchaseDate(dateFormat.parse(request.getParameter("purchaseDate")));
        equipment.setManufacturer(request.getParameter("manufacturer"));
        equipment.setSerialNumber(request.getParameter("serialNumber"));
        equipment.setLocation(request.getParameter("location"));
        equipment.setDescription(request.getParameter("description"));
        
        return equipment;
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
            // 忽略，继续尝试回退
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