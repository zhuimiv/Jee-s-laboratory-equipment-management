<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>

<c:set var="pageTitle" value="我的借用" />
<%@ include file="/WEB-INF/jsp/include/header.jsp" %>
<%@ include file="/WEB-INF/jsp/include/sidebar.jsp" %>

<div class="main-content">
    <div class="d-flex justify-content-between align-items-center mb-4">
        <h3>我的借用</h3>
        <div>
            <a class="btn btn-secondary" href="${pageContext.request.contextPath}/teacher/dashboard">返回仪表板</a>
        </div>
    </div>

    <div class="table-container">
        <table class="table table-hover">
            <thead>
                <tr>
                    <th>ID</th>
                    <th>设备</th>
                    <th>借用时间</th>
                    <th>预计归还</th>
                    <th>状态</th>
                    <th>操作</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach items="${borrowRecords}" var="record">
                    <tr>
                        <td>${record.id}</td>
                        <td>${record.equipmentName}</td>
                        <td><fmt:formatDate value="${record.borrowDate}" pattern="yyyy-MM-dd HH:mm"/></td>
                        <td><fmt:formatDate value="${record.expectedReturnDate}" pattern="yyyy-MM-dd HH:mm"/></td>
                        <td><span class="status-badge status-${record.status}">${record.statusDisplayName}</span></td>
                        <td>
                            <c:choose>
                                <c:when test="${record.status == 'pending'}">
                                    <span class="text-muted">等待审批</span>
                                </c:when>
                                <c:when test="${record.status == 'borrowed'}">
                                    <a class="btn btn-sm btn-outline-primary" href="${pageContext.request.contextPath}/borrow/view?id=${record.id}">归还</a>
                                </c:when>
                                <c:otherwise>
                                    <a class="btn btn-sm btn-outline-info" href="${pageContext.request.contextPath}/borrow/view?id=${record.id}">查看</a>
                                </c:otherwise>
                            </c:choose>
                        </td>
                    </tr>
                </c:forEach>

                <c:if test="${empty borrowRecords}">
                    <tr>
                        <td colspan="6" class="text-center text-muted">暂无借用记录</td>
                    </tr>
                </c:if>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="/WEB-INF/jsp/include/footer.jsp" %>