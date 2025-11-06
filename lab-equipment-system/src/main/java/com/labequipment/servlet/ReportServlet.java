package com.labequipment.servlet;

import com.labequipment.dao.BorrowRecordDAO;
import com.labequipment.dao.EquipmentDAO;
import com.labequipment.dao.UserDAO;
import com.labequipment.model.User;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

public class ReportServlet extends HttpServlet {

    private EquipmentDAO equipmentDAO = new EquipmentDAO();
    private BorrowRecordDAO borrowRecordDAO = new BorrowRecordDAO();
    private UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // 简单的统计页面：设备总数 / 借用记录总数 / 用户总数
        int totalEquipment = equipmentDAO.count();
        int totalBorrow = borrowRecordDAO.count();
        int totalUsers = userDAO.count();

        request.setAttribute("totalEquipment", totalEquipment);
        request.setAttribute("totalBorrow", totalBorrow);
        request.setAttribute("totalUsers", totalUsers);

        User user = (User) request.getSession(false).getAttribute("user");
        String role = (user != null) ? user.getRole() : "admin";
        // forward to WEB-INF/jsp/{role}/report_index.jsp
        String target = "/WEB-INF/jsp/" + role + "/report_index.jsp";
        request.getRequestDispatcher(target).forward(request, response);
    }
}
