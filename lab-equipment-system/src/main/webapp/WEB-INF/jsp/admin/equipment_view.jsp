<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<c:set var="pageTitle" value="设备详情" />
<%@ include file="/WEB-INF/jsp/include/header.jsp" %>
<%@ include file="/WEB-INF/jsp/include/sidebar.jsp" %>

    <div class="main-content">
        <div class="mb-3">
            <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/equipment/list">&larr; 返回列表</a>
        </div>

        <div class="detail-card">
            <h3>设备详情</h3>
            <hr/>
            <c:choose>
                <c:when test="${not empty equipment}">
                    <p><strong>ID:</strong> ${equipment.id}</p>
                    <p><strong>名称:</strong> ${equipment.equipmentName}</p>
                    <p><strong>型号:</strong> ${equipment.model}</p>
                    <p><strong>分类:</strong> ${equipment.categoryName}</p>
                    <p><strong>状态:</strong> ${equipment.statusDisplayName}</p>
                    <p><strong>位置:</strong> ${equipment.location}</p>
                    <p><strong>描述:</strong> ${equipment.description}</p>
                </c:when>
                <c:otherwise>
                    <div class="alert alert-warning">设备未找到或已被删除。</div>
                </c:otherwise>
            </c:choose>
        </div>
    </div>

    <!-- page scripts -->
    <script>
        // page scripts
    </script>

    <%@ include file="/WEB-INF/jsp/include/footer.jsp" %>
