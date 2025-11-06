<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>

<c:set var="pageTitle" value="注册" />
<%@ include file="/WEB-INF/jsp/include/header.jsp" %>

<div class="container mt-5">
    <div class="row justify-content-center">
        <div class="col-md-6">
            <div class="card">
                <div class="card-body">
                    <h4 class="card-title mb-4">注册新账号</h4>
                    <c:if test="${not empty error}">
                        <div class="alert alert-danger">${error}</div>
                    </c:if>
                    <c:if test="${not empty success}">
                        <div class="alert alert-success">${success}</div>
                    </c:if>
                    <form method="post" action="${pageContext.request.contextPath}/register" enctype="multipart/form-data">
                        <div class="mb-3">
                            <label class="form-label">用户名</label>
                            <input type="text" name="username" class="form-control" required />
                        </div>
                        <div class="mb-3">
                            <label class="form-label">密码</label>
                            <input type="password" name="password" class="form-control" required />
                        </div>
                        <div class="mb-3">
                            <label class="form-label">确认密码</label>
                            <input type="password" name="confirm" class="form-control" required />
                        </div>
                        <div class="mb-3">
                            <label class="form-label">真实姓名</label>
                            <input type="text" name="realName" class="form-control" />
                        </div>
                        <div class="mb-3">
                            <label class="form-label">昵称</label>
                            <input type="text" name="nickname" class="form-control" required />
                        </div>
                        <div class="mb-3">
                            <label class="form-label">邮箱</label>
                            <input type="email" name="email" class="form-control" required />
                        </div>
                        <input type="hidden" name="role" value="student" />
                        <div class="d-grid">
                            <button class="btn btn-primary">注册</button>
                        </div>
                        <div class="mt-3">
                            <label for="avatar" class="form-label">头像（可选，PNG/JPG，最大 2MB）</label>
                            <input type="file" id="avatar" name="avatar" class="form-control" accept="image/*">
                        </div>
                        <div class="mt-3 text-center">
                            <a href="${pageContext.request.contextPath}/login.jsp">返回登录</a>
                        </div>
                    </form>
                </div>
            </div>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/jsp/include/footer.jsp" %>
