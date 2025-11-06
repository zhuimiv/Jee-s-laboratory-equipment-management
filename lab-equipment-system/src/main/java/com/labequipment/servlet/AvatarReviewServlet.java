package com.labequipment.servlet;

import com.labequipment.dao.UserDAO;
import com.labequipment.model.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@WebServlet("/admin/avatar_review")
public class AvatarReviewServlet extends HttpServlet {

    private UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // 权限检查：仅 admin
        com.labequipment.model.User cur = (com.labequipment.model.User) req.getSession(false).getAttribute("user");
        if (cur == null || !"admin".equals(cur.getRole())) {
            resp.sendRedirect(req.getContextPath() + "/login.jsp");
            return;
        }

        // 查询待审核头像
        List<User> pending = userDAO.findByAvatarStatus("pending");
        req.setAttribute("pendingList", pending);
        req.getRequestDispatcher("/WEB-INF/jsp/admin/avatar_review.jsp").forward(req, resp);
    }
}
