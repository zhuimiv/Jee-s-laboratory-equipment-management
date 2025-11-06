<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%-- set pageTitle using request attribute to avoid using JSTL before header include --%>
<% request.setAttribute("pageTitle", "系统统计"); %>
<%@ include file="/WEB-INF/jsp/include/header.jsp" %>
<%@ include file="/WEB-INF/jsp/include/sidebar.jsp" %>

    <div class="main-content">
        <div class="container-fluid">
            <h3>系统统计</h3>
            <ul class="list-group">
                <li class="list-group-item">设备总数: ${totalEquipment}</li>
                <li class="list-group-item">借用记录总数: ${totalBorrow}</li>
                <li class="list-group-item">用户总数: ${totalUsers}</li>
            </ul>
        </div>
    </div>

    <!-- page scripts -->
    <script>
        // keep simple: no extra global scripts for report page currently
    </script>

    <%@ include file="/WEB-INF/jsp/include/footer.jsp" %>
