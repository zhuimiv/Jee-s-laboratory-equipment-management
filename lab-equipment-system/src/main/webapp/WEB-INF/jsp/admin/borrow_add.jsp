<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<c:set var="pageTitle" value="申请借用" />
<%@ include file="/WEB-INF/jsp/include/header.jsp" %>
<%@ include file="/WEB-INF/jsp/include/sidebar.jsp" %>

    <div class="main-content">
        <div class="form-card">
            <h3>申请借用</h3>
            <form method="post" action="${pageContext.request.contextPath}/borrow/add">
                <div class="mb-3">
                    <label class="form-label">设备</label>
                    <select name="equipmentId" class="form-select">
                        <c:forEach var="e" items="${availableEquipment}">
                            <option value="${e.id}">${e.equipmentName} (${e.location})</option>
                        </c:forEach>
                    </select>
                </div>
                <div class="mb-3">
                    <label class="form-label">借用目的</label>
                    <input type="text" name="purpose" class="form-control" />
                </div>
                <div class="row">
                    <div class="col-md-6 mb-3">
                        <label class="form-label">开始时间</label>
                        <input type="datetime-local" name="borrowDate" class="form-control" />
                    </div>
                    <div class="col-md-6 mb-3">
                        <label class="form-label">预计归还</label>
                        <input type="datetime-local" name="expectedReturnDate" class="form-control" />
                    </div>
                </div>
                <div class="d-flex justify-content-end">
                    <a class="btn btn-secondary me-2" href="${pageContext.request.contextPath}/equipment/list">取消</a>
                    <button type="submit" class="btn btn-primary">提交申请</button>
                </div>
            </form>
        </div>
    </div>

    <!-- page scripts -->
    <script>
        // keep default browser validation; no extra JS required currently
    </script>

    <%@ include file="/WEB-INF/jsp/include/footer.jsp" %>
