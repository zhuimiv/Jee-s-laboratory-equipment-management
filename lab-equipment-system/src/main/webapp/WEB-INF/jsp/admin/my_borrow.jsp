<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<c:set var="pageTitle" value="我的借用" />
<%@ include file="/WEB-INF/jsp/include/header.jsp" %>
<%@ include file="/WEB-INF/jsp/include/sidebar.jsp" %>

    <div class="main-content">
        <h3>我的借用记录</h3>
        <c:if test="${not empty borrowRecords}">
            <ul class="list-group">
                <c:forEach var="r" items="${borrowRecords}">
                    <li class="list-group-item">${r.id} - 设备:${r.equipmentId} - 状态:${r.status} - 目的:${r.purpose}</li>
                </c:forEach>
            </ul>
        <c:else>
            <p>暂无借用记录。</p>
        </c:if>

        <div class="mt-3">
            <a class="btn btn-secondary" href="${pageContext.request.contextPath}/equipment/list">返回设备列表</a>
        </div>
    </div>

    <!-- page scripts -->
    <script>
        // page scripts
    </script>

    <%@ include file="/WEB-INF/jsp/include/footer.jsp" %>
