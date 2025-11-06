<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<% request.setAttribute("pageTitle", "借用管理"); %>
<%@ include file="/WEB-INF/jsp/include/header.jsp" %>
<%@ include file="/WEB-INF/jsp/include/sidebar.jsp" %>

    <!-- 主内容区 -->
    <div class="main-content">
        <!-- 页面标题 -->
        <div class="d-flex justify-content-between align-items-center mb-4">
            <h2>借用管理</h2>
            <div>
                <span class="text-muted me-3">共 ${totalCount} 条记录</span>
            </div>
        </div>

        <!-- 消息提示 -->
        <c:if test="${not empty success}">
            <div class="alert alert-success alert-dismissible fade show" role="alert">
                <i class="fas fa-check-circle me-2"></i>${success}
                <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
            </div>
        </c:if>
        
        <c:if test="${not empty error}">
            <div class="alert alert-danger alert-dismissible fade show" role="alert">
                <i class="fas fa-exclamation-circle me-2"></i>${error}
                <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
            </div>
        </c:if>

        <!-- 筛选 -->
        <div class="card mb-4">
            <div class="card-body">
                <div class="row g-3 align-items-center">
                    <div class="col-md-3">
                        <select class="form-select filter-status" name="status" data-url="${pageContext.request.contextPath}/borrow/list">
                            <option value="">所有状态</option>
                            <option value="pending" ${param.status == 'pending' ? 'selected' : ''}>待审批</option>
                            <option value="approved" ${param.status == 'approved' ? 'selected' : ''}>已批准</option>
                            <option value="borrowed" ${param.status == 'borrowed' ? 'selected' : ''}>已借出</option>
                            <option value="returned" ${param.status == 'returned' ? 'selected' : ''}>已归还</option>
                            <option value="overdue" ${param.status == 'overdue' ? 'selected' : ''}>已逾期</option>
                        </select>
                    </div>
                    <div class="col-md-9 text-end">
                        <a href="${pageContext.request.contextPath}/borrow/add" 
                           class="btn btn-primary">
                            <i class="fas fa-plus me-2"></i>申请借用
                        </a>
                    </div>
                </div>
            </div>
        </div>

        <!-- 借用记录列表 -->
        <div class="table-container">
            <div class="table-responsive">
                <table class="table table-hover">
                    <thead class="table-light">
                        <tr>
                            <th>ID</th>
                            <th>设备名称</th>
                            <th>申请人</th>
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
                                <td>
                                    <strong>${record.equipmentName}</strong>
                                </td>
                                <td>
                                    ${record.userRealName}
                                    <br><small class="text-muted">${record.userName}</small>
                                </td>
                                <td>
                                    <fmt:formatDate value="${record.borrowDate}" pattern="yyyy-MM-dd HH:mm"/>
                                </td>
                                <td>
                                    <fmt:formatDate value="${record.expectedReturnDate}" pattern="yyyy-MM-dd HH:mm"/>
                                </td>
                                <td>
                                    <span class="status-badge status-${record.status}">
                                        ${record.statusDisplayName}
                                    </span>
                                    <c:if test="${record.overdue}">
                                        <span class="badge bg-danger ms-1">逾期</span>
                                    </c:if>
                                </td>
                                <td>
                                    <div class="btn-group btn-group-sm">
                                        <a href="${pageContext.request.contextPath}/borrow/view?id=${record.id}" 
                                           class="btn btn-outline-info" title="查看详情">
                                            <i class="fas fa-eye"></i>
                                        </a>
                                        
                                        <c:if test="${record.status == 'pending'}">
                                            <button type="button" class="btn btn-outline-success borrow-action" 
                                                    data-action="approve" data-id="${record.id}" data-approved="true" title="批准">
                                                <i class="fas fa-check"></i>
                                            </button>
                                            <button type="button" class="btn btn-outline-danger borrow-action" 
                                                    data-action="approve" data-id="${record.id}" data-approved="false" title="拒绝">
                                                <i class="fas fa-times"></i>
                                            </button>
                                        </c:if>
                                        
                                        <c:if test="${record.status == 'borrowed'}">
                                            <button type="button" class="btn btn-outline-primary borrow-action" 
                                                    data-action="return" data-id="${record.id}" title="归还">
                                                <i class="fas fa-undo"></i>
                                            </button>
                                        </c:if>
                                    </div>
                                </td>
                            </tr>
                        </c:forEach>
                        
                        <c:if test="${empty borrowRecords}">
                            <tr>
                                <td colspan="7" class="text-center text-muted py-4">
                                    <i class="fas fa-inbox fa-3x mb-3"></i>
                                    <h5>暂无借用记录</h5>
                                    <p>暂无相关借用记录</p>
                                </td>
                            </tr>
                        </c:if>
                    </tbody>
                </table>
            </div>
        </div>
    </div>

    <!-- 归还设备模态框 -->
    <div class="modal fade" id="returnModal" tabindex="-1">
        <div class="modal-dialog">
            <div class="modal-content">
                <div class="modal-header">
                    <h5 class="modal-title">归还设备</h5>
                    <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
                </div>
                <div class="modal-body">
                    <form id="returnForm">
                        <div class="mb-3">
                            <label for="returnCondition" class="form-label">归还状态</label>
                            <select class="form-select" id="returnCondition" name="condition" required>
                                <option value="">请选择归还状态</option>
                                <option value="完好">完好</option>
                                <option value="轻微磨损">轻微磨损</option>
                                <option value="需要维修">需要维修</option>
                                <option value="损坏">损坏</option>
                            </select>
                        </div>
                        <div class="mb-3">
                            <label for="returnRemark" class="form-label">备注说明</label>
                            <textarea class="form-control" id="returnRemark" name="remark" rows="3" 
                                      placeholder="请输入归还时的备注信息"></textarea>
                        </div>
                    </form>
                </div>
                <div class="modal-footer">
                    <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">取消</button>
                    <button type="button" class="btn btn-primary" id="confirmReturnBtn">确认归还</button>
                </div>
            </div>
        </div>
    </div>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.1.3/dist/js/bootstrap.bundle.min.js"></script>
    <script>
        let currentRecordId = null;

        <!-- filterByStatus is handled via delegated handler in footer -->

        function approveBorrow(id, approved) {
            if (confirm(approved ? '确定要批准这个借用申请吗？' : '确定要拒绝这个借用申请吗？')) {
                window.location.href = '${pageContext.request.contextPath}/borrow/approve?id=' + id + '&approved=' + approved;
            }
        }

        function returnEquipment(id) {
            currentRecordId = id;
            const modal = new bootstrap.Modal(document.getElementById('returnModal'));
            modal.show();
        }

        // 确认归还
        document.getElementById('confirmReturnBtn').addEventListener('click', function() {
            const condition = document.getElementById('returnCondition').value;
            if (!condition) {
                alert('请选择归还状态');
                return;
            }
            
            if (currentRecordId) {
                window.location.href = '${pageContext.request.contextPath}/borrow/return?id=' + currentRecordId + '&condition=' + encodeURIComponent(condition);
            }
        });

        // 授权操作按钮（批准/拒绝/归还）的事件委托
        document.addEventListener('click', function (e) {
            const btn = e.target.closest('.borrow-action');
            if (!btn) return;

            const action = btn.dataset.action;
            const id = btn.dataset.id;
            if (!action || !id) return;

            if (action === 'approve') {
                const approved = btn.dataset.approved === 'true';
                if (confirm(approved ? '确定要批准这个借用申请吗？' : '确定要拒绝这个借用申请吗？')) {
                    window.location.href = '${pageContext.request.contextPath}/borrow/approve?id=' + id + '&approved=' + approved;
                }
            } else if (action === 'return') {
                // 弹出归还弹窗
                currentRecordId = id;
                const modal = new bootstrap.Modal(document.getElementById('returnModal'));
                modal.show();
            }
        });

        // 页面加载完成后的处理
        document.addEventListener('DOMContentLoaded', function() {
            // 自动关闭提示消息
            const alerts = document.querySelectorAll('.alert');
            alerts.forEach(alert => {
                setTimeout(() => {
                    const bsAlert = new bootstrap.Alert(alert);
                    bsAlert.close();
                }, 5000);
            });
        });
    </script>
    <%@ include file="/WEB-INF/jsp/include/footer.jsp" %>