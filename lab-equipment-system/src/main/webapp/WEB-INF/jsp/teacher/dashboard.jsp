<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>

<c:set var="pageTitle" value="教师仪表板" />
<%@ include file="/WEB-INF/jsp/include/header.jsp" %>
<%@ include file="/WEB-INF/jsp/include/sidebar.jsp" %>

<div class="main-content">
    <!-- 页面标题 -->
    <div class="d-flex justify-content-between align-items-center mb-4">
        <h2>教师仪表板</h2>
        <div class="text-muted">
            <i class="fas fa-user me-1"></i>欢迎，${sessionScope.user.realName}
        </div>
    </div>

    <!-- 统计卡片 -->
    <div class="row mb-4">
        <div class="col-md-3 mb-3">
            <div class="stats-card">
                <div class="d-flex align-items-center">
                    <div class="icon bg-primary">
                        <i class="fas fa-desktop"></i>
                    </div>
                    <div class="ms-3">
                        <h3 class="mb-0">${totalEquipment}</h3>
                        <p class="text-muted mb-0">设备总数</p>
                    </div>
                </div>
            </div>
        </div>
        
        <div class="col-md-3 mb-3">
            <div class="stats-card">
                <div class="d-flex align-items-center">
                    <div class="icon bg-success">
                        <i class="fas fa-check-circle"></i>
                    </div>
                    <div class="ms-3">
                        <h3 class="mb-0">${availableEquipment}</h3>
                        <p class="text-muted mb-0">可借用设备</p>
                    </div>
                </div>
            </div>
        </div>
        
        <div class="col-md-3 mb-3">
            <div class="stats-card">
                <div class="d-flex align-items-center">
                    <div class="icon bg-warning">
                        <i class="fas fa-hand-holding"></i>
                    </div>
                    <div class="ms-3">
                        <h3 class="mb-0">${myBorrowCount}</h3>
                        <p class="text-muted mb-0">我的借用</p>
                    </div>
                </div>
            </div>
        </div>
        
        <div class="col-md-3 mb-3">
            <div class="stats-card">
                <div class="d-flex align-items-center">
                    <div class="icon bg-info">
                        <i class="fas fa-clock"></i>
                    </div>
                    <div class="ms-3">
                        <h3 class="mb-0">${pendingApprovals}</h3>
                        <p class="text-muted mb-0">待审批</p>
                    </div>
                </div>
            </div>
        </div>
    </div>

    <!-- 最近借用记录 -->
    <div class="row">
        <div class="col-md-8">
            <div class="recent-activity">
                <h5 class="mb-3">最近借用记录</h5>
                
                <c:forEach items="${recentBorrows}" var="borrow">
                    <div class="activity-item">
                        <div class="d-flex align-items-center">
                            <i class="fas fa-hand-holding text-primary me-3"></i>
                            <div>
                                <strong>${borrow.equipmentName}</strong>
                                <br>
                                <small class="text-muted">
                                    借用时间：<fmt:formatDate value="${borrow.borrowDate}" pattern="yyyy-MM-dd HH:mm"/>
                                    | 状态：${borrow.statusDisplayName}
                                </small>
                            </div>
                            <div class="ms-auto">
                                <c:choose>
                                    <c:when test="${borrow.status == 'pending'}">
                                        <span class="badge bg-warning">待审批</span>
                                    </c:when>
                                    <c:when test="${borrow.status == 'approved'}">
                                        <span class="badge bg-info">已批准</span>
                                    </c:when>
                                    <c:when test="${borrow.status == 'borrowed'}">
                                        <span class="badge bg-primary">已借出</span>
                                    </c:when>
                                    <c:when test="${borrow.status == 'returned'}">
                                        <span class="badge bg-success">已归还</span>
                                    </c:when>
                                </c:choose>
                            </div>
                        </div>
                    </div>
                </c:forEach>
                
                <c:if test="${empty recentBorrows}">
                    <div class="text-center text-muted py-4">
                        <i class="fas fa-inbox fa-2x mb-3"></i>
                        <p>暂无借用记录</p>
                    </div>
                </c:if>
            </div>
        </div>
        
        <div class="col-md-4">
            <div class="recent-activity">
                <h5 class="mb-3">快速操作</h5>
                <div class="d-grid gap-2">
                    <a href="${pageContext.request.contextPath}/equipment/list" 
                       class="btn btn-primary">
                        <i class="fas fa-list me-2"></i>浏览设备
                    </a>
                    <a href="${pageContext.request.contextPath}/borrow/add" 
                       class="btn btn-success">
                        <i class="fas fa-plus me-2"></i>申请借用
                    </a>
                    <a href="${pageContext.request.contextPath}/borrow/myRecords" 
                       class="btn btn-info">
                        <i class="fas fa-history me-2"></i>借用历史
                    </a>
                </div>
            </div>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/jsp/include/footer.jsp" %>