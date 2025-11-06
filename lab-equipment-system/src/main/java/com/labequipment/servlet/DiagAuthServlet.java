package com.labequipment.servlet;

import com.labequipment.dao.UserDAO;
import com.labequipment.model.User;
import com.labequipment.util.BCryptUtil;
import com.labequipment.util.DBUtil;
import com.labequipment.util.MD5Util;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;

/**
 * 临时诊断 Servlet：用于验证数据库连接与用户名/密码验证流程。
 * 使用方法（GET）：/diag/auth_check?username=admin&password=123456
 * 仅用于调试，诊断完成后请删除或禁用该 Servlet。
 */
@WebServlet("/diag/auth_check")
public class DiagAuthServlet extends HttpServlet {

    private UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json;charset=UTF-8");
        String username = req.getParameter("username");
        String password = req.getParameter("password");

        try (PrintWriter out = resp.getWriter()) {
            StringBuilder sb = new StringBuilder();
            sb.append('{');

            // DB connectivity
            boolean dbOk = DBUtil.testConnection();
            sb.append("\"dbOk\":" + dbOk + ",");

            if (username == null || username.trim().isEmpty() || password == null) {
                sb.append("\"error\":\"usage: /diag/auth_check?username=XXX&password=YYY\"");
                sb.append('}');
                out.println(sb.toString());
                return;
            }

            User exist = null;
            try {
                exist = userDAO.findByUsername(username.trim());
            } catch (Exception e) {
                sb.append("\"userLookupError\":\"").append(escapeJson(e.getMessage())).append("\"");
                sb.append('}');
                out.println(sb.toString());
                return;
            }

            sb.append("\"userFound\":" + (exist != null) + ",");
            if (exist == null) {
                sb.append("\"message\":\"user not found\"");
                sb.append('}');
                out.println(sb.toString());
                return;
            }

            String stored = exist.getPassword();
            // mask stored hash: show prefix and length only
            String masked = "<null>";
            if (stored != null) {
                String prefix = stored.length() > 6 ? stored.substring(0, 6) : stored;
                masked = prefix + "..(len=" + stored.length() + ")";
            }
            sb.append("\"storedMask\":\"").append(escapeJson(masked)).append("\",");

            boolean bcryptOk = BCryptUtil.verify(password, stored);
            boolean md5Ok = MD5Util.verifyPassword(password, stored);
            sb.append("\"bcrypt\":" + bcryptOk + ",");
            sb.append("\"md5\":" + md5Ok + ",");

            sb.append("\"userId\":" + exist.getId() + ",");
            sb.append("\"status\":" + exist.getStatus());

            sb.append('}');
            out.println(sb.toString());
        }
    }

    private String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "\\r");
    }
}
