<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>

<c:set var="pageTitle" value="设备管理" />
<%@ include file="/WEB-INF/jsp/include/header.jsp" %>
<%@ include file="/WEB-INF/jsp/include/sidebar.jsp" %>

<div class="main-content">
    <div class="d-flex justify-content-between align-items-center mb-4">
        <h3>设备管理</h3>
        <div>
            <a href="${pageContext.request.contextPath}/equipment/add" class="btn btn-primary btn-sm">
                <i class="fas fa-plus me-1"></i> 添加设备
            </a>
        </div>
    </div>

    <div class="table-container">
        <table class="table table-hover table-bordered align-middle">
            <thead class="table-light">
            <tr>
                <th style="width:60px">#</th>
                <th>名称 / 制造商</th>
                <th>型号</th>
                <th>分类</th>
                <th>状态</th>
                <th>位置</th>
                <th>价格</th>
                <th style="width:130px">操作</th>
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
                        <span class="status-badge status-${equipment.status}">
                            ${equipment.statusDisplayName}
                        </span>
                    </td>
                    <td>${equipment.location}</td>
                    <td>¥${equipment.price}</td>
                    <td>
                        <div class="btn-group btn-group-sm">
                            <a href="${pageContext.request.contextPath}/equipment/view?id=${equipment.id}" 
                               class="btn btn-outline-info" title="查看详情">
                                <i class="fas fa-eye"></i>
                            </a>
                            <a href="${pageContext.request.contextPath}/equipment/edit?id=${equipment.id}" 
                               class="btn btn-outline-primary" title="编辑">
                                <i class="fas fa-edit"></i>
                            </a>
                            <button type="button" class="btn btn-outline-danger btn-delete" data-id="${equipment.id}" title="删除">
                                <i class="fas fa-trash"></i>
                            </button>
                        </div>
                    </td>
                </tr>
            </c:forEach>

            <c:if test="${empty equipmentList}">
                <tr>
                    <td colspan="8" class="text-center text-muted py-4">
                        <i class="fas fa-inbox fa-3x mb-3"></i>
                        <h5>暂无设备数据</h5>
                        <p>点击"添加设备"按钮创建新设备</p>
                    </td>
                </tr>
            </c:if>
            </tbody>
        </table>
    </div>
</div>

<!-- 删除确认模态框 -->
<div class="modal fade" id="deleteModal" tabindex="-1">
    <div class="modal-dialog">
        <div class="modal-content">
            <div class="modal-header">
                <h5 class="modal-title">确认删除</h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
            </div>
            <div class="modal-body">
                <p>确定要删除这个设备吗？此操作不可撤销。</p>
            </div>
            <div class="modal-footer">
                <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">取消</button>
                <button type="button" class="btn btn-danger" id="confirmDeleteBtn">确认删除</button>
            </div>
        </div>
    </div>
</div>

<script>
    // 使用事件委托，避免在属性中嵌入 EL 表达式导致工具链警告
    let deleteId = null;

    document.addEventListener('click', function (e) {
        const btn = e.target.closest('.btn-delete');
        if (btn) {
            deleteId = btn.dataset.id;
            const modal = new bootstrap.Modal(document.getElementById('deleteModal'));
            modal.show();
        }
    });

    document.getElementById('confirmDeleteBtn').addEventListener('click', function () {
        if (deleteId) {
            window.location.href = '${pageContext.request.contextPath}/equipment/delete?id=' + deleteId;
        }
    });

    // 页面加载完成后的处理
    document.addEventListener('DOMContentLoaded', function () {
        // 自动关闭提示消息
        const alerts = document.querySelectorAll('.alert');
        alerts.forEach(alert => setTimeout(() => new bootstrap.Alert(alert).close(), 5000));
    });
</script>

<%@ include file="/WEB-INF/jsp/include/footer.jsp" %>