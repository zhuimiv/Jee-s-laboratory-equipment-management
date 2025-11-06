<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<% request.setAttribute("pageTitle", "编辑个人资料"); %>
<%@ include file="/WEB-INF/jsp/include/header.jsp" %>
<%@ include file="/WEB-INF/jsp/include/sidebar.jsp" %>
<div class="main-content">
    <h3>编辑个人资料</h3>
    <c:if test="${not empty error}"><div class="alert alert-danger">${error}</div></c:if>
    <c:if test="${not empty success}"><div class="alert alert-success">${success}</div></c:if>

    <form method="post" action="${pageContext.request.contextPath}/user/profile_edit">
        <div class="mb-3">
            <label class="form-label">用户名</label>
            <input type="text" class="form-control" value="${sessionScope.user.username}" disabled />
        </div>
        <div class="mb-3">
            <label class="form-label">真实姓名</label>
            <input type="text" name="realName" class="form-control" value="${sessionScope.user.realName}" />
        </div>
        <div class="mb-3">
            <label class="form-label">邮箱</label>
            <input type="email" name="email" class="form-control" value="${sessionScope.user.email}" />
        </div>
        <div class="mb-3">
            <label class="form-label">手机号</label>
            <input type="text" name="phone" class="form-control" value="${sessionScope.user.phone}" />
        </div>
        <hr/>
        <div class="mb-3">
            <label class="form-label">新密码（留空不修改）</label>
            <input type="password" name="newPassword" class="form-control" />
        </div>
        <div class="mb-3">
            <label class="form-label">确认新密码</label>
            <input type="password" name="confirm" class="form-control" />
        </div>
        <div class="d-grid">
            <button class="btn btn-primary">保存修改</button>
        </div>
        <div class="mt-3">
            <a href="${pageContext.request.contextPath}/user/profile" class="btn btn-secondary">取消</a>
        </div>
    </form>
</div>
</body>
</html>
