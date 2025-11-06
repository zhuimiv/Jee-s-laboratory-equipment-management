<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="头像审核" />
<%@ include file="/WEB-INF/jsp/include/header.jsp" %>
<%@ include file="/WEB-INF/jsp/include/sidebar.jsp" %>

    <div class="main-content">
        <div class="container-fluid">
            <h3>待审核头像</h3>

            <c:if test="${not empty sessionScope.error}">
                <div class="alert alert-danger">${sessionScope.error}</div>
                <c:remove var="error" scope="session" />
            </c:if>
            <c:if test="${not empty sessionScope.success}">
                <div class="alert alert-success">${sessionScope.success}</div>
                <c:remove var="success" scope="session" />
            </c:if>

            <table class="table table-bordered">
                <thead>
                <tr>
                    <th>ID</th>
                    <th>用户名</th>
                    <th>头像预览</th>
                    <th>状态</th>
                    <th>提交时间</th>
                    <th>操作</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="u" items="${pendingList}">
                    <tr>
                        <td>${u.id}</td>
                        <td>${u.username}</td>
                        <td>
                            <c:if test="${not empty u.avatarPath}">
                                <img src="${pageContext.request.contextPath}${u.avatarPath}" alt="avatar" style="max-width:80px;max-height:80px;" />
                            </c:if>
                        </td>
                        <td>${u.avatarStatus}</td>
                        <td><c:out value="${u.avatarReviewTime}"/></td>
                        <td>
                            <form method="post" action="${pageContext.request.contextPath}/admin/avatar_audit" style="display:inline">
                                <input type="hidden" name="userId" value="${u.id}" />
                                <input type="hidden" name="action" value="approve" />
                                <button type="submit" class="btn btn-sm btn-success">通过</button>
                            </form>
                            <form method="post" action="${pageContext.request.contextPath}/admin/avatar_audit" style="display:inline" class="confirm-action" data-message="确定驳回该头像？">
                                <input type="hidden" name="userId" value="${u.id}" />
                                <input type="hidden" name="action" value="reject" />
                                <button type="submit" class="btn btn-sm btn-danger">驳回</button>
                            </form>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </div>
    </div>

        <script>
            // confirm-action 表单确认提示
            document.addEventListener('DOMContentLoaded', function(){
                document.querySelectorAll('form.confirm-action').forEach(function(f){
                    f.addEventListener('submit', function(e){
                        var msg = f.getAttribute('data-message') || '确定要继续此操作吗？';
                        if (!confirm(msg)) {
                            e.preventDefault();
                        }
                    });
                });
            });
        </script>

        <%@ include file="/WEB-INF/jsp/include/footer.jsp" %>
