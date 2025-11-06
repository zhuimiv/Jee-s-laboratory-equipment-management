package com.labequipment.servlet;

import com.labequipment.dao.UserDAO;
import com.labequipment.model.User;
import com.labequipment.util.MD5Util;
import com.labequipment.util.BCryptUtil;
import com.labequipment.util.DBUtil;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

public class LoginServlet extends HttpServlet {
    
    private UserDAO userDAO = new UserDAO();
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        // 检查是否已经登录
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("user") != null) {
            User user = (User) session.getAttribute("user");
            redirectToHome(request, response, user);
            return;
        }
        
        // 显示登录页面
        request.getRequestDispatcher("/login.jsp").forward(request, response);
    }
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        // 设置编码
        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/html;charset=UTF-8");
        
        // 获取参数并做防御性清洗
        String username = request.getParameter("username");
        String password = request.getParameter("password");
        if (username != null) username = username.trim();
        if (password != null) password = password.trim();

        // 入口日志
        System.out.println("[INFO] LoginServlet.doPost - login attempt. username='" + username + "' from IP=" + getClientIpAddress(request));

        try {
        
            // 参数验证（已经 trim 过，避免重复）
            if (username == null || username.isEmpty() || 
                password == null || password.isEmpty()) {
                request.setAttribute("error", "用户名和密码不能为空");
                request.getRequestDispatcher("/login.jsp").forward(request, response);
                return;
            }
        
        // 逐步迁移到 BCrypt 的认证策略：
        // 1) 先按照用户名查找用户记录
        // 2) 如果用户存在，优先使用 BCrypt 验证
        // 3) 如果 BCrypt 验证失败但 MD5 验证成功，则在数据库中将该用户密码迁移为 BCrypt（平滑升级）
            User user = null;
            User exist = userDAO.findByUsername(username);
            System.out.println("[DEBUG] Login attempt for username='" + username + "' ; user found? " + (exist != null));

            // 如果未找到用户，先检查数据库是否可用，避免将数据库不可用导致的情况误报为用户名或密码错误
            if (exist == null) {
                boolean dbOk = DBUtil.testConnection();
                if (!dbOk) {
                    System.err.println("[ERROR] 数据库不可用，登录失败（可能是未配置 JDBC/数据库未启动）。");
                    request.setAttribute("error", "无法连接数据库，请检查数据库配置或启动数据库服务");
                    request.getRequestDispatcher("/login.jsp").forward(request, response);
                    return;
                }
            }
        if (exist != null) {
            String stored = exist.getPassword();
            // 防御性处理：去掉存储密码可能包含的前后空白，避免导入/迁移数据中出现的不可见字符导致校验失败
            if (stored != null) {
                stored = stored.trim();
            }
            System.out.println("[DEBUG] Stored password hash for user=" + exist.getUsername() + " -> " + (stored == null ? "<null>" : stored));
            boolean bc = BCryptUtil.verify(password, stored);
            boolean md5 = MD5Util.verifyPassword(password, stored);
            System.out.println("[DEBUG] BCrypt.verify=" + bc + ", MD5.verify=" + md5);
            // 情况 A：已经是 BCrypt 哈希
                if (bc) {
                    user = exist;
                } else if (md5) {
                // 情况 B：旧 MD5 哈希，登录成功后迁移到 BCrypt
                String newHash = BCryptUtil.hash(password);
                if (userDAO.updatePassword(exist.getId(), newHash)) {
                    exist.setPassword(newHash);
                    user = exist;
                } else {
                    // 更新失败，仍允许基于 MD5 的登录以不阻断用户，但记录警告
                        System.err.println("[WARN] 密码迁移失败（MD5->BCrypt），允许 MD5 登录: userId=" + exist.getId());
                    user = exist; // 允许登录（兼容策略），但应在后续单独修复
                }
            } else {
                // 未通过密码验证，仍保留下面的回退逻辑（DB 不可用或明文老数据兼容）
            }
        }

        // 如果还未认证成功，保留老的兼容与开发回退逻辑
        if (user == null) {
            // 老逻辑：兼容明文存储并升级为 MD5（保留原行为以防影响历史数据迁移）
            if (exist != null) {
                String stored = exist.getPassword();
                if (stored != null && stored.equals(password)) {
                    String newHash = MD5Util.md5(password);
                    if (userDAO.updatePassword(exist.getId(), newHash)) {
                        // 若升级为 MD5 后，尝试再用 MD5 登录（之前的代码逻辑）
                        User u = userDAO.findByUsernameAndPassword(username.trim(), newHash);
                        if (u != null) user = u;
                    }
                }
            }

            // DB 不可用的开发回退
            if (user == null) {
                boolean dbOk = DBUtil.testConnection();
                if (!dbOk && isDevEnv()) {
                    if ("admin".equals(username.trim()) && "123456".equals(password)) {
                        user = new User();
                        user.setId(0);
                        user.setUsername("admin");
                        user.setRealName("内置管理员");
                        user.setRole("admin");
                        user.setStatus(1);
                        System.err.println("[WARN] 数据库不可用，开发模式下使用内置管理员回退登录");
                    }
                }
            }

            if (user == null) {
                request.setAttribute("error", "用户名或密码错误");
                request.setAttribute("username", username);
                request.getRequestDispatcher("/login.jsp").forward(request, response);
                return;
            }
        }
        
            if (user.getStatus() != 1) {
                System.err.println("[WARN] Login failed: account disabled for userId=" + user.getId() + ", status=" + user.getStatus());
                request.setAttribute("error", "账户已被禁用，请联系管理员");
                request.setAttribute("username", username);
                request.getRequestDispatcher("/login.jsp").forward(request, response);
                return;
            }
        
            // 登录成功，创建会话
            HttpSession session = request.getSession();
            session.setAttribute("user", user);
            session.setMaxInactiveInterval(30 * 60); // 30分钟

            System.out.println("[INFO] User logged in successfully: userId=" + user.getId() + ", username='" + user.getUsername() + "'");
        
    // 记录登录日志（会将 userAgent 一并记录）
    recordLoginLog(request, user);
        
        // 重定向到首页
        redirectToHome(request, response, user);
        } catch (Exception ex) {
            // 捕获并记录任意未预期的异常，向用户显示通用错误信息
            ex.printStackTrace();
            request.setAttribute("error", "登录过程中发生内部错误，请稍后重试");
            request.getRequestDispatcher("/login.jsp").forward(request, response);
        }
    }
    
    /**
     * 根据用户角色重定向到相应的首页
     */
    private void redirectToHome(HttpServletRequest request, HttpServletResponse response, User user)
            throws ServletException, IOException {
        // 项目中的首页 JSP 放置在 WEB-INF/jsp 目录下，无法通过外部直接访问。
        // 因此这里使用内部转发（forward）到对应的 JSP，而不是 sendRedirect。
        String role = user.getRole();

        // 使用重定向到统一的 Dashboard 路径，让 DashboardServlet 负责准备页面数据并转发到 JSP
        switch (role) {
            case "admin":
                response.sendRedirect(request.getContextPath() + "/admin/dashboard");
                break;
            case "teacher":
                response.sendRedirect(request.getContextPath() + "/teacher/dashboard");
                break;
            case "student":
                response.sendRedirect(request.getContextPath() + "/student/dashboard");
                break;
            default:
                response.sendRedirect(request.getContextPath() + "/login.jsp");
        }
    }
    
    /**
     * 记录登录日志
     */
    private void recordLoginLog(HttpServletRequest request, User user) {
        try {
            String ipAddress = getClientIpAddress(request);
            String userAgent = request.getHeader("User-Agent");

            // 这里可以添加日志记录逻辑，打印 userAgent 防止未使用警告
            System.out.println("用户登录: " + user.getUsername() + ", IP: " + ipAddress + ", Agent: " + userAgent + ", 时间: " + new java.util.Date());
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 判断当前是否为开发环境（通过环境变量 APP_ENV 或系统属性 app.env）
     */
    private boolean isDevEnv() {
        String env = System.getenv("APP_ENV");
        if (env != null) {
            if ("dev".equalsIgnoreCase(env) || "development".equalsIgnoreCase(env)) {
                return true;
            }
        }

        String sys = System.getProperty("app.env");
        return sys != null && ("dev".equalsIgnoreCase(sys) || "development".equalsIgnoreCase(sys));
    }
    
    /**
     * 获取客户端IP地址
     */
    private String getClientIpAddress(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        
        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty()) {
            return xRealIp;
        }
        
        return request.getRemoteAddr();
    }
}