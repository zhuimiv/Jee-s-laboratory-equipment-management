package com.labequipment.filter;

import javax.servlet.*;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.regex.Pattern;

public class AuthFilter implements Filter {
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest httpReq = (HttpServletRequest) request;
        HttpServletResponse httpResp = (HttpServletResponse) response;
        HttpSession session = httpReq.getSession(false);

        // 计算相对于 contextPath 的请求路径
        String uri = httpReq.getRequestURI();
        String context = httpReq.getContextPath();
        String path = uri.substring(context.length());

        // 放行白名单：登录页/接口、注销、错误页、以及常见静态资源扩展名
        // 可按需扩展或改为读取配置
        if (isPublicPath(path)) {
            chain.doFilter(request, response);
            return;
        }

        // 未登录则重定向到登录页
        if (session == null || session.getAttribute("user") == null) {
            // 如果是 AJAX 请求，返回 401 以便前端处理；否则重定向到登录页
            String xrw = httpReq.getHeader("X-Requested-With");
            if ("XMLHttpRequest".equalsIgnoreCase(xrw)) {
                httpResp.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            } else {
                httpResp.sendRedirect(context + "/login.jsp");
            }
            return;
        }

        chain.doFilter(request, response);
    }

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {}
    @Override
    public void destroy() {}

    private static final Pattern STATIC_EXT = Pattern.compile(".*\\.(css|js|png|jpg|jpeg|gif|ico|svg|woff2?|map)$", Pattern.CASE_INSENSITIVE);

    private boolean isPublicPath(String path) {
        if (path == null) return true;

        // 直接允许根和登录相关路径
        if ("/".equals(path) || "/login".equals(path) || "/login.jsp".equals(path) || "/logout".equals(path)) {
            return true;
        }

        // 错误页面、公开目录（如果项目使用）
        if (path.startsWith("/error/") || path.startsWith("/public/") || path.startsWith("/assets/")) {
            return true;
        }

        // 静态资源按扩展名放行
        if (STATIC_EXT.matcher(path).matches()) {
            return true;
        }

        return false;
    }
}