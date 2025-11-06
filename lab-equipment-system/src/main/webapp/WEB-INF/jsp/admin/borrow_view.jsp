<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<c:set var="pageTitle" value="借用详情" />
<%@ include file="/WEB-INF/jsp/include/header.jsp" %>
<%@ include file="/WEB-INF/jsp/include/sidebar.jsp" %>

    <div class="main-content">
        <div class="mb-3">
            <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/borrow/list">&larr; 返回借用列表</a>
        </div>

        <div class="detail-card">
            <h3>借用详情</h3>
            <hr/>
            <c:choose>
                <c:when test="${not empty borrowRecord}">
                    <p><strong>ID:</strong> ${borrowRecord.id}</p>
                    <p><strong>设备ID:</strong> ${borrowRecord.equipmentId}</p>
                    <p><strong>申请人:</strong> ${borrowRecord.userRealName} (${borrowRecord.userName})</p>
                    <p><strong>借用时间:</strong> <fmt:formatDate value="${borrowRecord.borrowDate}" pattern="yyyy-MM-dd HH:mm"/></p>
                    <p><strong>预计归还:</strong> <fmt:formatDate value="${borrowRecord.expectedReturnDate}" pattern="yyyy-MM-dd HH:mm"/></p>
                    <p><strong>目的:</strong> ${borrowRecord.purpose}</p>
                    <p><strong>状态:</strong> ${borrowRecord.statusDisplayName}</p>
                </c:when>
                <c:otherwise>
                    <div class="alert alert-warning">借用记录未找到。</div>
                </c:otherwise>
            </c:choose>
        </div>
    </div>

    <!-- page scripts -->
    <script>
        // nothing special yet for borrow view
    </script>

    <%@ include file="/WEB-INF/jsp/include/footer.jsp" %>
