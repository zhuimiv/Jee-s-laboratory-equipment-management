<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="用户管理" />
<%@ include file="/WEB-INF/jsp/include/header.jsp" %>
<%@ include file="/WEB-INF/jsp/include/sidebar.jsp" %>

    <div class="main-content">
        <div class="container-fluid">
            <h3>用户列表</h3>
            <c:if test="${not empty error}">
                <div class="alert alert-danger">${error}</div>
            </c:if>
            <table class="table table-striped">
                <thead>
                <tr>
                    <th>ID</th>
                    <th>用户名</th>
                    <th>真实姓名</th>
                    <th>角色</th>
                    <th>状态</th>
                    <th>操作</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="u" items="${userList}">
                    <tr>
                        <td>${u.id}</td>
                        <td>${u.username}</td>
                        <td>${u.realName}</td>
                        <td>${u.role}</td>
                        <td>${u.status}</td>
                        <td>
                            <c:if test="${sessionScope.user != null && sessionScope.user.role == 'admin'}">
                                <c:choose>
                                    <c:when test="${u.id != sessionScope.user.id && u.role != 'admin'}">
                                        <form method="post" action="${pageContext.request.contextPath}/user/delete" style="display:inline" class="confirm-delete" data-username="${u.username}">
                                            <input type="hidden" name="id" value="${u.id}" />
                                            <button type="submit" class="btn btn-sm btn-danger">删除</button>
                                        </form>
                                        &nbsp;
                                    </c:when>
                                </c:choose>
                                <a href="${pageContext.request.contextPath}/user/view?id=${u.id}" class="btn btn-sm btn-secondary">查看</a>
                            </c:if>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </div>
    </div>

    <!-- page scripts -->
    <script>
        // keep inline confirm for now; will sweep EL-in-JS later
    </script>

    <%@ include file="/WEB-INF/jsp/include/footer.jsp" %>
