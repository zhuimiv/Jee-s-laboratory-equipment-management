<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>

<c:set var="pageTitle" value="设备列表（教师）" />
<%@ include file="/WEB-INF/jsp/include/header.jsp" %>
<%@ include file="/WEB-INF/jsp/include/sidebar.jsp" %>

<div class="main-content">
    <div class="d-flex justify-content-between align-items-center mb-3">
        <h3>设备列表（教师视图）</h3>
        <div>
            <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/teacher/dashboard">返回仪表板</a>
        </div>
    </div>

    <div class="card mb-3">
        <div class="card-body">
            <form method="get" action="${pageContext.request.contextPath}/equipment/search" class="row g-3 align-items-center">
                <div class="col-md-4">
                    <div class="input-group">
                        <span class="input-group-text"><i class="fas fa-search"></i></span>
                        <input type="text" class="form-control" name="keyword" placeholder="搜索设备名称、型号或制造商" value="${keyword}">
                    </div>
                </div>
                <div class="col-md-3">
                    <select class="form-select filter-status" name="status" data-url="${pageContext.request.contextPath}/equipment/list">
                        <option value="">所有状态</option>
                        <option value="available" ${param.status == 'available' ? 'selected' : ''}>可用</option>
                        <option value="borrowed" ${param.status == 'borrowed' ? 'selected' : ''}>已借出</option>
                        <option value="maintenance" ${param.status == 'maintenance' ? 'selected' : ''}>维护中</option>
                        <option value="scraped" ${param.status == 'scraped' ? 'selected' : ''}>已报废</option>
                    </select>
                </div>
                <div class="col-md-2">
                    <button type="submit" class="btn btn-outline-primary">
                        <i class="fas fa-search me-2"></i>搜索
                    </button>
                </div>
                <div class="col-md-3 text-end">
                    <span class="text-muted">共 ${totalCount} 条记录</span>
                </div>
            </form>
        </div>
    </div>

    <div class="table-container">
        <div class="table-responsive">
            <table class="table table-hover">
                <thead class="table-light">
                    <tr>
                        <th>ID</th>
                        <th>设备名称</th>
                        <th>型号</th>
                        <th>分类</th>
                        <th>状态</th>
                        <th>位置</th>
                        <th>价格</th>
                        <th>操作</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach items="${equipmentList}" var="equipment">
                        <tr>
                            <td>${equipment.id}</td>
                            <td>
                                <strong>${equipment.equipmentName}</strong>
                                <br><small class="text-muted">${equipment.manufacturer}</small>
                            </td>
                            <td>${equipment.model}</td>
                            <td>${equipment.categoryName}</td>
                            <td>
                                <span class="status-badge status-${equipment.status}">${equipment.statusDisplayName}</span>
                            </td>
                            <td>${equipment.location}</td>
                            <td>¥${equipment.price}</td>
                            <td>
                                <div class="btn-group btn-group-sm">
                                    <a href="${pageContext.request.contextPath}/equipment/view?id=${equipment.id}" class="btn btn-outline-info" title="查看详情">
                                        <i class="fas fa-eye"></i>
                                    </a>
                                    <!-- 教师可以发起借用申请 -->
                                    <a href="${pageContext.request.contextPath}/borrow/add?equipmentId=${equipment.id}" class="btn btn-outline-success" title="申请借用">
                                        <i class="fas fa-hand-holding"></i>
                                    </a>
                                </div>
                            </td>
                        </tr>
                    </c:forEach>

                    <c:if test="${empty equipmentList}">
                        <tr>
                            <td colspan="8" class="text-center text-muted py-4">
                                <i class="fas fa-inbox fa-3x mb-3"></i>
                                <h5>暂无设备数据</h5>
                            </td>
                        </tr>
                    </c:if>
                </tbody>
            </table>
        </div>
    </div>
</div>

<script>
    function filterByStatus(status) {
        if (status) {
            window.location.href = '${pageContext.request.contextPath}/equipment/list?status=' + status;
        } else {
            window.location.href = '${pageContext.request.contextPath}/equipment/list';
        }
    }
<!-- filterByStatus handled by delegated handler in footer -->

<%@ include file="/WEB-INF/jsp/include/footer.jsp" %>