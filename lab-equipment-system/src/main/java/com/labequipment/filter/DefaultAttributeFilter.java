package com.labequipment.filter;

import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * 全局过滤器：为常见 JSP EL 变量注入安全默认值，避免因 Servlet 未设置属性导致的页面错误。
 * 只在属性为 null 时注入默认值，不覆盖已有属性。
 */
@WebFilter(urlPatterns = {"/admin/*", "/teacher/*", "/student/*"})
public class DefaultAttributeFilter implements Filter {

    private static final Set<String> INT_ATTRS = new HashSet<>(Arrays.asList(
            "availableCount","borrowedCount","userCount","monthlyActivityCount",
            "computerCount","instrumentCount","toolCount","networkCount","officeCount",
            "equipmentCount","maintenanceCount","scrapedCount"
    ));

    private static final Set<String> JSON_ATTRS = new HashSet<>(Arrays.asList(
            "statusCountsJson","categoryLabelsJson","categoryCountsJson"
    ));

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        if (request instanceof HttpServletRequest) {
            for (String a : INT_ATTRS) {
                Object v = request.getAttribute(a);
                if (v == null) {
                    request.setAttribute(a, 0);
                }
            }

            for (String j : JSON_ATTRS) {
                Object v = request.getAttribute(j);
                if (v == null) {
                    request.setAttribute(j, "[]");
                }
            }

            if (request.getAttribute("error") == null) request.setAttribute("error", "");
            if (request.getAttribute("success") == null) request.setAttribute("success", "");
        }

        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
    }
}
