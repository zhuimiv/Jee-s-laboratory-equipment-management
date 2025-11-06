<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<% request.setAttribute("pageTitle", "个人资料 - 头像上传"); %>
<%@ include file="/WEB-INF/jsp/include/header.jsp" %>
<%@ include file="/WEB-INF/jsp/include/sidebar.jsp" %>

    <div class="main-content">
        <div class="container-fluid">
            <h3>个人资料</h3>
            <c:if test="${not empty error}">
                <div class="alert alert-danger">${error}</div>
            </c:if>
            <c:if test="${not empty success}">
                <div class="alert alert-success">${success}</div>
            </c:if>

            <div class="mb-3">
                <label class="form-label">当前头像：</label>
                <div>
                    <c:choose>
                        <c:when test="${not empty sessionScope.user.avatarPath}">
                            <img src="${pageContext.request.contextPath}${sessionScope.user.avatarPath}" alt="avatar" style="max-width:150px;">
                            <div>审核状态：${sessionScope.user.avatarStatus}</div>
                        </c:when>
                        <c:otherwise>
                            <p class="text-muted">尚未上传头像</p>
                        </c:otherwise>
                    </c:choose>
                </div>
            </div>

            <form method="post" action="${pageContext.request.contextPath}/user/avatar/upload" enctype="multipart/form-data">
                <div class="mb-3">
                    <label for="avatar" class="form-label">选择头像（PNG/JPG，最大 2MB）</label>
                    <input type="file" id="avatar" name="avatar" class="form-control" accept="image/*" required>
                </div>
                <button type="submit" class="btn btn-primary">上传头像</button>
                <a class="btn btn-secondary" href="${pageContext.request.contextPath}/">返回</a>
                <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/user/profile_edit">编辑资料</a>
            </form>
        </div>
    </div>

    <!-- page scripts -->
    <script>
        // simple client-side validation for avatar input
        document.addEventListener('DOMContentLoaded', function(){
            const avatarInput = document.getElementById('avatar');
            if(avatarInput){
                avatarInput.addEventListener('change', function(){
                    const file = this.files[0];
                    if(file && file.size > 2 * 1024 * 1024){
                        alert('头像文件不能大于 2MB');
                        this.value = '';
                    }
                });
            }
        });
    </script>

    <%@ include file="/WEB-INF/jsp/include/footer.jsp" %>
