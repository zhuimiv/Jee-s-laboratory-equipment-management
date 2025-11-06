<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<div class="sidebar position-fixed" style="width:250px;">
    <div class="p-3 text-center text-white">
        <h4><i class="fas fa-flask me-2"></i>设备管理系统</h4>
    </div>
    <%-- 根据当前登录用户的角色调整仪表板的路径（默认 admin） --%>
    <c:set var="dashPath" value="${pageContext.request.contextPath}/admin/dashboard" />
    <c:if test="${not empty sessionScope.user}">
        <c:choose>
            <c:when test="${sessionScope.user.role == 'teacher'}">
                <c:set var="dashPath" value="${pageContext.request.contextPath}/teacher/dashboard" />
            </c:when>
            <c:when test="${sessionScope.user.role == 'student'}">
                <c:set var="dashPath" value="${pageContext.request.contextPath}/student/dashboard" />
            </c:when>
            <c:otherwise>
                <c:set var="dashPath" value="${pageContext.request.contextPath}/admin/dashboard" />
            </c:otherwise>
        </c:choose>
    </c:if>
    <ul class="nav flex-column">
        <li class="nav-item">
            <a class="nav-link" href="${dashPath}">
                <i class="fas fa-tachometer-alt me-2"></i>仪表板
            </a>
        </li>

        <%-- 设备管理：登录用户均可见 --%>
        <li class="nav-item">
            <a class="nav-link" href="${pageContext.request.contextPath}/equipment/list">
                <i class="fas fa-desktop me-2"></i>设备管理
            </a>
        </li>

        <%-- 借用相关：管理员/教师可查看审批列表；教师/学生可申请并查看自己的记录 --%>
        <c:if test="${not empty sessionScope.user and (sessionScope.user.role == 'admin' or sessionScope.user.role == 'teacher')}">
            <li class="nav-item">
                <a class="nav-link" href="${pageContext.request.contextPath}/borrow/list">
                    <i class="fas fa-clipboard-list me-2"></i>借用审批
                </a>
            </li>
        </c:if>

        <c:if test="${not empty sessionScope.user and (sessionScope.user.role == 'teacher' or sessionScope.user.role == 'student')}">
            <li class="nav-item">
                <a class="nav-link" href="${pageContext.request.contextPath}/borrow/add">
                    <i class="fas fa-plus-circle me-2"></i>申请借用
                </a>
            </li>
            <li class="nav-item">
                <a class="nav-link" href="${pageContext.request.contextPath}/borrow/myRecords">
                    <i class="fas fa-list-ul me-2"></i>我的借用
                </a>
            </li>
        </c:if>

        <%-- 用户管理与统计：仅管理员可见 --%>
        <c:if test="${not empty sessionScope.user and sessionScope.user.role == 'admin'}">
            <li class="nav-item">
                <a class="nav-link" href="${pageContext.request.contextPath}/user/list">
                    <i class="fas fa-users me-2"></i>用户管理
                </a>
            </li>
            <li class="nav-item">
                <a class="nav-link" href="${pageContext.request.contextPath}/report/index">
                    <i class="fas fa-chart-bar me-2"></i>统计报表
                </a>
            </li>
        </c:if>

        <%-- 登录/退出 按会话显示 --%>
        <c:choose>
            <c:when test="${not empty sessionScope.user}">
                <li class="nav-item">
                    <a class="nav-link" href="${pageContext.request.contextPath}/logout">
                        <i class="fas fa-sign-out-alt me-2"></i>退出登录
                    </a>
                </li>
            </c:when>
            <c:otherwise>
                <li class="nav-item">
                    <a class="nav-link" href="${pageContext.request.contextPath}/login.jsp">
                        <i class="fas fa-sign-in-alt me-2"></i>登录
                    </a>
                </li>
            </c:otherwise>
        </c:choose>
    </ul>
</div>

<style>
    /* 统一侧边栏样式，避免在个别页面丢失 */
    .sidebar{background:linear-gradient(135deg,#667eea 0%,#764ba2 100%);min-height:100vh}
    .sidebar .nav-link{color:rgba(255,255,255,0.85);transition:all .2s}
    .sidebar .nav-link:hover,.sidebar .nav-link.active{color:#fff;background:rgba(255,255,255,0.06)}
    .main-content{margin-left:250px;padding:20px}
</style>
