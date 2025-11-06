package com.labequipment.servlet;

import com.labequipment.dao.SystemLogDAO;
import com.labequipment.dao.UserDAO;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/admin/avatar_audit")
public class AvatarAuditServlet extends HttpServlet {

    private UserDAO userDAO = new UserDAO();
    private SystemLogDAO logDAO = new SystemLogDAO();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        com.labequipment.model.User cur = (com.labequipment.model.User) req.getSession(false).getAttribute("user");
        if (cur == null || !"admin".equals(cur.getRole())) {
            resp.sendRedirect(req.getContextPath() + "/login.jsp");
            return;
        }

        String action = req.getParameter("action"); // approve or reject
        String idStr = req.getParameter("userId");
        if (action == null || idStr == null) {
            resp.sendRedirect(req.getContextPath() + "/admin/avatar_review");
            return;
        }

        try {
            int userId = Integer.parseInt(idStr);
            String status = "rejected".equalsIgnoreCase(action) ? "rejected" : "approved";
            boolean ok = userDAO.updateAvatarStatus(userId, status, cur.getId());

            try {
                String ip = req.getRemoteAddr();
                String ua = req.getHeader("User-Agent");
                logDAO.saveLog(cur.getId(), action + " avatar userId=" + userId, ip, ua);
            } catch (Exception ignore) {}

            if (!ok) {
                req.getSession().setAttribute("error", "审核操作执行失败");
            } else {
                req.getSession().setAttribute("success", "已处理用户头像审核（userId=" + userId + ", action=" + status + ")");
            }
        } catch (NumberFormatException e) {
            req.getSession().setAttribute("error", "无效的用户ID");
        }

        resp.sendRedirect(req.getContextPath() + "/admin/avatar_review");
    }
}
