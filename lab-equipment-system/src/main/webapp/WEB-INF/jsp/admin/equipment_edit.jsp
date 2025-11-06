<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<c:set var="pageTitle" value="编辑设备" />
<%@ include file="/WEB-INF/jsp/include/header.jsp" %>
<%@ include file="/WEB-INF/jsp/include/sidebar.jsp" %>

    <div class="main-content">
        <div class="form-card">
            <h3>编辑设备</h3>
            <hr/>
            <c:choose>
                <c:when test="${not empty equipment}">
                    <form method="post" action="${pageContext.request.contextPath}/equipment/edit">
                        <input type="hidden" name="id" value="${equipment.id}" />
                        <div class="mb-3">
                            <label class="form-label">名称</label>
                            <input type="text" class="form-control" name="equipmentName" value="${equipment.equipmentName}"/>
                        </div>
                        <div class="mb-3">
                            <label class="form-label">型号</label>
                            <input type="text" class="form-control" name="model" value="${equipment.model}"/>
                        </div>
                        <div class="mb-3">
                            <label class="form-label">存放位置</label>
                            <input type="text" class="form-control" name="location" value="${equipment.location}"/>
                        </div>
                        <div class="mb-3">
                            <label class="form-label">描述</label>
                            <textarea class="form-control" name="description">${equipment.description}</textarea>
                        </div>
                        <button type="submit" class="btn btn-primary">保存</button>
                        <a class="btn btn-secondary" href="${pageContext.request.contextPath}/equipment/list">取消</a>
                    </form>
                </c:when>
                <c:otherwise>
                    <div class="alert alert-warning">设备未找到，无法编辑。</div>
                </c:otherwise>
            </c:choose>
        </div>
    </div>

    <!-- page scripts -->
    <script>
        // page-specific JS can go here
    </script>

    <%@ include file="/WEB-INF/jsp/include/footer.jsp" %>
