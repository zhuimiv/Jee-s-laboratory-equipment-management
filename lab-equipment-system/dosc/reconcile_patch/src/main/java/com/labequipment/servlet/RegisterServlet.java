package com.labequipment.servlet;

import com.labequipment.dao.UserDAO;
import com.labequipment.model.User;
import com.labequipment.util.BCryptUtil;

import javax.imageio.ImageIO;
import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.Part;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@WebServlet("/register")
@MultipartConfig(fileSizeThreshold = 1024 * 1024, // 1MB
        maxFileSize = 2 * 1024 * 1024, // 2MB
        maxRequestSize = 5 * 1024 * 1024)
public class RegisterServlet extends HttpServlet {

    private UserDAO userDAO = new UserDAO();

    private static final Set<String> ALLOWED_TYPES = new HashSet<>(Arrays.asList("image/png", "image/jpeg", "image/jpg"));
    private static final long MAX_FILE_SIZE = 2L * 1024L * 1024L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/jsp/register.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String username = req.getParameter("username");
        String password = req.getParameter("password");
        String confirm = req.getParameter("confirm");
    String realName = req.getParameter("realName");
    String nickname = req.getParameter("nickname");
        String email = req.getParameter("email");
        String phone = req.getParameter("phone");
        String role = req.getParameter("role");

        if (username == null || username.trim().isEmpty() || password == null || password.length() < 6) {
            req.setAttribute("error", "用户名和密码不能为空；密码至少6位");
            req.getRequestDispatcher("/WEB-INF/jsp/register.jsp").forward(req, resp);
            return;
        }
        if (nickname == null || nickname.trim().isEmpty()) {
            req.setAttribute("error", "昵称不能为空");
            req.getRequestDispatcher("/WEB-INF/jsp/register.jsp").forward(req, resp);
            return;
        }
        if (!password.equals(confirm)) {
            req.setAttribute("error", "两次输入的密码不一致");
            req.getRequestDispatcher("/WEB-INF/jsp/register.jsp").forward(req, resp);
            return;
        }

        if (userDAO.findByUsername(username) != null) {
            req.setAttribute("error", "用户名已存在");
            req.getRequestDispatcher("/WEB-INF/jsp/register.jsp").forward(req, resp);
            return;
        }
        if (userDAO.findByNickname(nickname) != null) {
            req.setAttribute("error", "昵称已被占用，请换一个");
            req.getRequestDispatcher("/WEB-INF/jsp/register.jsp").forward(req, resp);
            return;
        }

        // 支持 multipart/form-data（可选头像上传）
        Part avatarPart = null;
        boolean hasAvatar = false;
        if (req.getContentType() != null && req.getContentType().toLowerCase().startsWith("multipart/")) {
            try {
                avatarPart = req.getPart("avatar");
                if (avatarPart != null && avatarPart.getSize() > 0) hasAvatar = true;
            } catch (Exception ignore) {
                // ignore and treat as no avatar
            }
        }

        User u = new User();
        u.setUsername(username.trim());
    u.setNickname(nickname == null ? null : nickname.trim());
        // 使用 BCrypt 存储新注册用户的密码（安全替代旧的 MD5）
        u.setPassword(BCryptUtil.hash(password));
        u.setRealName(realName);
        u.setEmail(email);
        u.setPhone(phone);
        u.setRole(role == null || role.isEmpty() ? "student" : role);
    // 默认接收系统公告
    u.setSubscribeAnnouncements(true);

        // 若请求带有头像，先暂时不写入 DB，保存头像文件后再把路径写入 user 并在保存时一并插入
        String savedRelativePath = null;
        if (hasAvatar && avatarPart != null) {
            String contentType = avatarPart.getContentType();
            if (!ALLOWED_TYPES.contains(contentType)) {
                req.setAttribute("error", "头像仅支持 PNG/JPEG 格式");
                req.getRequestDispatcher("/WEB-INF/jsp/register.jsp").forward(req, resp);
                return;
            }
            if (avatarPart.getSize() > MAX_FILE_SIZE) {
                req.setAttribute("error", "头像文件太大，最大允许 2MB");
                req.getRequestDispatcher("/WEB-INF/jsp/register.jsp").forward(req, resp);
                return;
            }

            String uploadsDir = getServletContext().getRealPath("/uploads/avatars");
            File uploads = new File(uploadsDir);
            if (!uploads.exists() && !uploads.mkdirs()) {
                req.setAttribute("error", "服务器无法创建上传目录");
                req.getRequestDispatcher("/WEB-INF/jsp/register.jsp").forward(req, resp);
                return;
            }

            String ext = "image/png".equals(contentType) ? ".png" : ".jpg";
            String filename = "avatar_new_" + UUID.randomUUID().toString() + ext;
            File saved = new File(uploads, filename);

            Path tmpPath = null;
            try (InputStream in = avatarPart.getInputStream()) {
                tmpPath = Files.createTempFile("avatar_reg_", ext);
                Files.copy(in, tmpPath, StandardCopyOption.REPLACE_EXISTING);
                BufferedImage img = ImageIO.read(tmpPath.toFile());
                if (img == null) {
                    Files.deleteIfExists(tmpPath);
                    req.setAttribute("error", "上传的文件不是有效的图片");
                    req.getRequestDispatcher("/WEB-INF/jsp/register.jsp").forward(req, resp);
                    return;
                }
                Files.move(tmpPath, saved.toPath(), StandardCopyOption.REPLACE_EXISTING);
                savedRelativePath = "/uploads/avatars/" + filename;
            } catch (IOException e) {
                if (tmpPath != null) try { Files.deleteIfExists(tmpPath); } catch (IOException ignore) {}
                req.setAttribute("error", "保存头像失败: " + e.getMessage());
                req.getRequestDispatcher("/WEB-INF/jsp/register.jsp").forward(req, resp);
                return;
            }
        }

        // 若上传了头像，设置初始 avatar_path/avatar_status（pending）并保存
        if (savedRelativePath != null) {
            u.setAvatarPath(savedRelativePath);
            u.setAvatarStatus("pending");
        } else {
            u.setAvatarPath(null);
            u.setAvatarStatus(null);
        }

        if (userDAO.save(u)) {
            req.setAttribute("success", "注册成功，请使用登录页面登录");
            req.getRequestDispatcher("/WEB-INF/jsp/login.jsp").forward(req, resp);
        } else {
            // 如果保存失败，尝试删除已保存的头像文件以避免垃圾文件
            if (savedRelativePath != null) {
                try { Files.deleteIfExists(new File(getServletContext().getRealPath(savedRelativePath)).toPath()); } catch (IOException ignore) {}
            }
            req.setAttribute("error", "注册失败，请稍后重试");
            req.getRequestDispatcher("/WEB-INF/jsp/register.jsp").forward(req, resp);
        }
    }
}
