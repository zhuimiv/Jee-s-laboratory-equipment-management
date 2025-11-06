package com.labequipment.servlet;

import com.labequipment.dao.UserDAO;
import com.labequipment.model.User;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;

public class UserServlet extends HttpServlet {

    private UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getPathInfo();
        if (action == null) action = "/list";

        switch (action) {
            case "/list":
                listUsers(request, response);
                break;
            case "/view":
                viewUser(request, response);
                break;
            case "/delete":
                deleteUser(request, response);
                break;
            default:
                listUsers(request, response);
        }
    }

    private void deleteUser(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User cur = getCurrentUser(request);
        HttpSession session = request.getSession();
        if (cur == null || !"admin".equals(cur.getRole())) {
            session.setAttribute("error", "只有管理员可以删除用户");
            response.sendRedirect(request.getContextPath() + "/user/list");
            return;
        }

        try {
            int id = Integer.parseInt(request.getParameter("id"));
            User target = userDAO.findById(id);
            if (target == null) {
                session.setAttribute("error", "指定的用户不存在");
                response.sendRedirect(request.getContextPath() + "/user/list");
                return;
            }

            // 禁止删除当前登录用户
            if (target.getId() == cur.getId()) {
                session.setAttribute("error", "不能删除当前登录的用户");
                response.sendRedirect(request.getContextPath() + "/user/list");
                return;
            }

            // 禁止删除任一管理员账户以防止误删
            if ("admin".equals(target.getRole())) {
                session.setAttribute("error", "不能删除角色为 admin 的用户");
                response.sendRedirect(request.getContextPath() + "/user/list");
                return;
            }

            if (userDAO.delete(id)) {
                // 记录操作到 system_logs
                try {
                    com.labequipment.dao.SystemLogDAO logDAO = new com.labequipment.dao.SystemLogDAO();
                    String ip = request.getRemoteAddr();
                    String ua = request.getHeader("User-Agent");
                    logDAO.saveLog(cur.getId(), "delete user id=" + id, ip, ua);
                } catch (Exception ignore) {}

                session.setAttribute("success", "用户已删除");
            } else {
                session.setAttribute("error", "删除用户失败");
            }
        } catch (NumberFormatException e) {
            session.setAttribute("error", "无效的用户ID");
        }

        response.sendRedirect(request.getContextPath() + "/user/list");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // For now no write operations implemented here
        doGet(request, response);
    }

    private void listUsers(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        List<User> users = userDAO.findAll();
        request.setAttribute("userList", users);

        User user = getCurrentUser(request);
        String target = getTargetPage(user, "user_list.jsp");
        request.getRequestDispatcher(target).forward(request, response);
    }

    private void viewUser(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            int id = Integer.parseInt(request.getParameter("id"));
            User u = userDAO.findById(id);
            if (u == null) {
                request.setAttribute("error", "用户不存在");
                listUsers(request, response);
                return;
            }
            request.setAttribute("user", u);
            User cur = getCurrentUser(request);
            String target = getTargetPage(cur, "user_view.jsp");
            request.getRequestDispatcher(target).forward(request, response);
        } catch (NumberFormatException e) {
            request.setAttribute("error", "无效的用户ID");
            listUsers(request, response);
        }
    }

    private com.labequipment.model.User getCurrentUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) return (User) session.getAttribute("user");
        return null;
    }

    private String getTargetPage(User user, String pageName) {
        if (user == null) return "/login.jsp";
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

        return candidate;
    }
}
