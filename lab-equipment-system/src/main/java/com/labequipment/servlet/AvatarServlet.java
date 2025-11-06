package com.labequipment.servlet;

import com.labequipment.dao.UserDAO;
import com.labequipment.model.User;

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

@WebServlet("/user/avatar/upload")
@MultipartConfig(fileSizeThreshold = 1024 * 1024, // 1MB
        maxFileSize = 2 * 1024 * 1024, // 2MB
        maxRequestSize = 5 * 1024 * 1024)
public class AvatarServlet extends HttpServlet {

    private UserDAO userDAO = new UserDAO();

    private static final Set<String> ALLOWED_TYPES = new HashSet<>(Arrays.asList("image/png", "image/jpeg", "image/jpg"));
    // 限制与 MultipartConfig 保持一致：2MB
    private static final long MAX_FILE_SIZE = 2L * 1024L * 1024L;

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // 仅允许已登录用户
        User user = (User) req.getSession(false).getAttribute("user");
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/login.jsp");
            return;
        }

        Part filePart = req.getPart("avatar");
        if (filePart == null || filePart.getSize() == 0) {
            req.setAttribute("error", "请选择要上传的头像图片");
            req.getRequestDispatcher("/WEB-INF/jsp/user/profile.jsp").forward(req, resp);
            return;
        }
        String contentType = filePart.getContentType();
        if (!ALLOWED_TYPES.contains(contentType)) {
            req.setAttribute("error", "头像仅支持 PNG/JPEG 格式");
            req.getRequestDispatcher("/WEB-INF/jsp/user/profile.jsp").forward(req, resp);
            return;
        }

        if (filePart.getSize() > MAX_FILE_SIZE) {
            req.setAttribute("error", "头像文件太大，最大允许 2MB");
            req.getRequestDispatcher("/WEB-INF/jsp/user/profile.jsp").forward(req, resp);
            return;
        }

        // 保存到 webapps/lab-equipment-system/uploads/avatars
        String uploadsDir = getServletContext().getRealPath("/uploads/avatars");
        File uploads = new File(uploadsDir);
        if (!uploads.exists() && !uploads.mkdirs()) {
            req.setAttribute("error", "服务器无法创建上传目录");
            req.getRequestDispatcher("/WEB-INF/jsp/user/profile.jsp").forward(req, resp);
            return;
        }

        String ext = "image/png".equals(contentType) ? ".png" : ".jpg";
        String filename = "avatar_" + user.getId() + "_" + UUID.randomUUID().toString() + ext;
        File saved = new File(uploads, filename);

        // 先把流写到临时文件并校验内容是真正的图片
        Path tmpPath = null;
        try (InputStream in = filePart.getInputStream()) {
            tmpPath = Files.createTempFile("avatar_upload_", ext);
            Files.copy(in, tmpPath, StandardCopyOption.REPLACE_EXISTING);

            // 使用 ImageIO 校验图片内容
            try {
                BufferedImage img = ImageIO.read(tmpPath.toFile());
                if (img == null) {
                    Files.deleteIfExists(tmpPath);
                    req.setAttribute("error", "上传的文件不是有效的图片");
                    req.getRequestDispatcher("/WEB-INF/jsp/user/profile.jsp").forward(req, resp);
                    return;
                }
            } catch (IOException ex) {
                Files.deleteIfExists(tmpPath);
                req.setAttribute("error", "图片验证失败");
                req.getRequestDispatcher("/WEB-INF/jsp/user/profile.jsp").forward(req, resp);
                return;
            }
        } catch (IOException e) {
            e.printStackTrace();
            req.setAttribute("error", "保存头像临时文件失败: " + e.getMessage());
            req.getRequestDispatcher("/WEB-INF/jsp/user/profile.jsp").forward(req, resp);
            return;
        }

        // 防止目录遍历：验证目标路径在 uploads 目录下
        try {
            Path uploadsCanonical = uploads.getCanonicalFile().toPath();
            Path target = saved.getCanonicalFile().toPath();
            if (!target.getParent().toRealPath().startsWith(uploadsCanonical.toRealPath())) {
                Files.deleteIfExists(tmpPath);
                req.setAttribute("error", "非法的保存路径");
                req.getRequestDispatcher("/WEB-INF/jsp/user/profile.jsp").forward(req, resp);
                return;
            }
        } catch (IOException e) {
            // ignore and continue to move file
        }

        try {
            Files.move(tmpPath, saved.toPath(), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            e.printStackTrace();
            try { Files.deleteIfExists(tmpPath); } catch (IOException ignore) {}
            req.setAttribute("error", "保存头像失败: " + e.getMessage());
            req.getRequestDispatcher("/WEB-INF/jsp/user/profile.jsp").forward(req, resp);
            return;
        }

        // 更新数据库 avatar_path 并设为 pending，仅在 DB 更新成功后显示 success
        String relativePath = "/uploads/avatars/" + filename;
        if (userDAO.updateAvatarPath(user.getId(), relativePath)) {
            // 刷新 session 中的 user 对象可选：重新查询用户
            User refreshed = userDAO.findById(user.getId());
            req.getSession().setAttribute("user", refreshed);

            req.setAttribute("success", "头像上传成功，已提交审核");
            req.getRequestDispatcher("/WEB-INF/jsp/user/profile.jsp").forward(req, resp);
        } else {
            // 若 DB 更新失败，删除刚保存的文件以避免垃圾文件残留
            try { Files.deleteIfExists(saved.toPath()); } catch (IOException ignore) {}
            req.setAttribute("error", "更新头像信息失败，请稍后重试");
            req.getRequestDispatcher("/WEB-INF/jsp/user/profile.jsp").forward(req, resp);
        }
    }
}
