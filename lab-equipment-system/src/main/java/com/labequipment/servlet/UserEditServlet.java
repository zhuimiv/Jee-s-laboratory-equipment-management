package com.labequipment.servlet;

import com.labequipment.dao.UserDAO;
import com.labequipment.model.User;
import com.labequipment.util.MD5Util;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet("/user/profile_edit")
public class UserEditServlet extends HttpServlet {

    private UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (session == null) {
            resp.sendRedirect(req.getContextPath() + "/login.jsp");
            return;
        }
        User user = (User) session.getAttribute("user");
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/login.jsp");
            return;
        }
        req.setAttribute("user", user);
        req.getRequestDispatcher("/WEB-INF/jsp/user/profile_edit.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (session == null) {
            resp.sendRedirect(req.getContextPath() + "/login.jsp");
            return;
        }
        User cur = (User) session.getAttribute("user");
        if (cur == null) {
            resp.sendRedirect(req.getContextPath() + "/login.jsp");
            return;
        }

        String realName = req.getParameter("realName");
        String email = req.getParameter("email");
        String phone = req.getParameter("phone");
        String newPassword = req.getParameter("newPassword");
        String confirm = req.getParameter("confirm");

        cur.setRealName(realName);
        cur.setEmail(email);
        cur.setPhone(phone);

        boolean ok = true;
        if (newPassword != null && !newPassword.isEmpty()) {
            if (!newPassword.equals(confirm)) {
                req.setAttribute("error", "两次输入的新密码不一致");
                req.setAttribute("user", cur);
                req.getRequestDispatcher("/WEB-INF/jsp/user/profile_edit.jsp").forward(req, resp);
                return;
            }
            // 更新密码
            ok = userDAO.updatePassword(cur.getId(), MD5Util.md5(newPassword));
        }

        if (ok) {
            // 更新其他信息
            ok = userDAO.update(cur);
        }

        if (ok) {
            User refreshed = userDAO.findById(cur.getId());
            req.getSession().setAttribute("user", refreshed);
            req.setAttribute("success", "个人信息已更新");
            req.getRequestDispatcher("/WEB-INF/jsp/user/profile.jsp").forward(req, resp);
        } else {
            req.setAttribute("error", "更新失败，请稍后重试");
            req.setAttribute("user", cur);
            req.getRequestDispatcher("/WEB-INF/jsp/user/profile_edit.jsp").forward(req, resp);
        }
    }
}
