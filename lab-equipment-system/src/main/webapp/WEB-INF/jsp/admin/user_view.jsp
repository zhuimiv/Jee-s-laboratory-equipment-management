<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<c:set var="pageTitle" value="用户详情" />
<%@ include file="/WEB-INF/jsp/include/header.jsp" %>
<%@ include file="/WEB-INF/jsp/include/sidebar.jsp" %>

<div class="main-content">
    <div class="d-flex justify-content-between align-items-center mb-4">
        <h3>用户详情</h3>
        <div>
            <a class="btn btn-secondary" href="${pageContext.request.contextPath}/user/list">返回列表</a>
        </div>
    </div>

    <c:if test="${not empty error}">
        <div class="alert alert-danger">${error}</div>
    </c:if>

    <c:if test="${not empty user}">
        <div class="card mb-4">
            <div class="card-body">
                <dl class="row">
                    <dt class="col-sm-3">用户名</dt>
                    <dd class="col-sm-9">${user.username}</dd>

                    <dt class="col-sm-3">真实姓名</dt>
                    <dd class="col-sm-9">${user.realName}</dd>

                    <dt class="col-sm-3">角色</dt>
                    <dd class="col-sm-9">${user.role}</dd>

                    <dt class="col-sm-3">邮箱</dt>
                    <dd class="col-sm-9">${user.email}</dd>

                    <dt class="col-sm-3">电话</dt>
                    <dd class="col-sm-9">${user.phone}</dd>

                    <dt class="col-sm-3">状态</dt>
                    <dd class="col-sm-9">${user.status == 1 ? '正常' : '禁用'}</dd>
                </dl>
            </div>
        </div>
    </c:if>
</div>

<%@ include file="/WEB-INF/jsp/include/footer.jsp" %>
