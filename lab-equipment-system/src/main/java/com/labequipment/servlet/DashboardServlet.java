package com.labequipment.servlet;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import com.labequipment.dao.EquipmentDAO;
import com.labequipment.dao.BorrowRecordDAO;
import com.labequipment.dao.UserDAO;
import com.labequipment.model.User;
import java.util.Map;

public class DashboardServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // 获取请求路径，处理空路径情况
        String servletPath = req.getServletPath();
        if (servletPath == null || servletPath.trim().isEmpty()) {
            resp.sendRedirect(req.getContextPath() + "/login.jsp");
            return;
        }

        // 拆分路径获取角色（admin/teacher/student）
        String[] parts = servletPath.split("/");
        if (parts.length < 3) {
            resp.sendRedirect(req.getContextPath() + "/login.jsp");
            return;
        }
        String role = parts[1];
        String targetJsp = "/WEB-INF/jsp/" + role + "/dashboard.jsp";

        // 初始化数据访问层对象
        EquipmentDAO equipmentDAO = new EquipmentDAO();
        BorrowRecordDAO borrowRecordDAO = new BorrowRecordDAO();

        // 1. 通用数据：所有角色都需要的可用设备数量
        int availableCount = equipmentDAO.countByStatus("available");
        req.setAttribute("availableCount", availableCount);

        // 2. 通用数据：当前用户的借用记录数量（需登录状态）
        // 从 session 中尝试获取当前用户的 ID（LoginServlet 存储的是 session attribute "user"）
        Object userObj = req.getSession().getAttribute("user");
        Integer userId = null;
        if (userObj instanceof User) {
            userId = ((User) userObj).getId();
        } else {
            // 兼容旧代码或其他逻辑：检查是否存在单独的 userId 属性
            Object uid = req.getSession().getAttribute("userId");
            if (uid instanceof Integer) userId = (Integer) uid;
        }

        if (userId != null) {
            int myBorrowCount = borrowRecordDAO.countByUserId(userId);
            req.setAttribute("myBorrowCount", myBorrowCount);
        } else {
            // 未登录或无 ID 时设置默认值，避免 JSP 取空值报错
            req.setAttribute("myBorrowCount", 0);
        }

        // 3. 管理员专属数据
        if ("admin".equals(role)) {
            // 设备总数量及各状态数量
            int equipmentCount = equipmentDAO.count();
            int borrowedCount = equipmentDAO.countByStatus("borrowed");
            int maintenanceCount = equipmentDAO.countByStatus("maintenance");
            int scrapedCount = equipmentDAO.countByStatus("scraped");
            req.setAttribute("equipmentCount", equipmentCount);
            req.setAttribute("borrowedCount", borrowedCount);
            req.setAttribute("maintenanceCount", maintenanceCount);
            req.setAttribute("scrapedCount", scrapedCount);

            // 用户总数
            int userCount = new UserDAO().count();
            req.setAttribute("userCount", userCount);

            // 设备状态统计JSON（用于图表）
            String statusCountsJson = "[" + availableCount + ", " + borrowedCount + ", " + maintenanceCount + ", " + scrapedCount + "]";
            req.setAttribute("statusCountsJson", statusCountsJson);

            // 设备分类统计（用于图表）
            Map<String, Integer> categoryCounts = equipmentDAO.getCategoryCounts();
            StringBuilder labelsJson = new StringBuilder("[");
            StringBuilder countsJson = new StringBuilder("[");
            boolean first = true;
            for (Map.Entry<String, Integer> entry : categoryCounts.entrySet()) {
                if (!first) {
                    labelsJson.append(", ");
                    countsJson.append(", ");
                }
                // 处理特殊字符，避免JSON格式错误
                String label = entry.getKey().replace("\\", "\\\\").replace("\"", "\\\"");
                labelsJson.append('"').append(label).append('"');
                countsJson.append(entry.getValue());
                first = false;
            }
            labelsJson.append("]");
            countsJson.append("]");
            req.setAttribute("categoryLabelsJson", labelsJson.toString());
            req.setAttribute("categoryCountsJson", countsJson.toString());

            // 其他可能用到的默认值（根据JSP需求补充）
            req.setAttribute("monthlyActivityCount", 0);
            req.setAttribute("computerCount", 0);
            req.setAttribute("instrumentCount", 0);
            req.setAttribute("toolCount", 0);
            req.setAttribute("networkCount", 0);
            req.setAttribute("officeCount", 0);
        }

        // 4. 教师专属数据
        if ("teacher".equals(role)) {
            // 教师可查看的设备总数（可根据实际权限过滤，这里默认全部）
            int teacherViewableEquipCount = equipmentDAO.count();
            req.setAttribute("teacherViewableEquipCount", teacherViewableEquipCount);

            // 教师可能需要的借用中设备数量
            int teacherBorrowedCount = equipmentDAO.countByStatus("borrowed");
            req.setAttribute("teacherBorrowedCount", teacherBorrowedCount);
        }

        // 5. 学生专属数据
        if ("student".equals(role)) {
            // 学生可借用的设备数量（即可用设备）
            req.setAttribute("studentBorrowableCount", availableCount);

            // 学生可能需要的总设备数量
            int totalEquipForStudent = equipmentDAO.count();
            req.setAttribute("totalEquipForStudent", totalEquipForStudent);
        }

        // 转发到对应角色的仪表板页面
        req.getRequestDispatcher(targetJsp).forward(req, resp);
    }
}