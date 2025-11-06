<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>

<c:set var="pageTitle" value="申请借用" />
<%@ include file="/WEB-INF/jsp/include/header.jsp" %>
<%@ include file="/WEB-INF/jsp/include/sidebar.jsp" %>

<div class="main-content">
    <h3>申请借用</h3>
    <p>此处将显示借用申请表单（选择设备、借用起止时间、用途等）。</p>
    <a class="btn btn-primary" href="${pageContext.request.contextPath}/teacher/dashboard">返回仪表板</a>
</div>

<%@ include file="/WEB-INF/jsp/include/footer.jsp" %>