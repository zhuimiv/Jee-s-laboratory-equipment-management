<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<c:set var="pageTitle" value="管理员仪表板" />
<%@ include file="/WEB-INF/jsp/include/header.jsp" %>
<%@ include file="/WEB-INF/jsp/include/sidebar.jsp" %>

        <style>
            /* 合并样式来自用户提供的模板 */
            .sidebar { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); min-height: 100vh; width: 250px; position: fixed; top: 0; left: 0; z-index: 1000; }
            .main-content { margin-left: 250px; padding: 20px; }
            .sidebar .p-3 { background: rgba(255,255,255,0.05); border-bottom: 1px solid rgba(255,255,255,0.1); text-align: center; color: white; }
            .sidebar .nav-link { color: rgba(255,255,255,0.85); transition: all .2s; padding: .8rem 1.5rem; }
            .sidebar .nav-link:hover, .sidebar .nav-link.active { color: #fff; background: rgba(255,255,255,0.06); border-left: 3px solid #fff; }
            .stats-card { background-color: #fff; border-radius: 8px; box-shadow: 0 2px 8px rgba(0,0,0,0.08); padding: 1.5rem; transition: box-shadow .2s ease; }
            .chart-container { background-color: #fff; border-radius: 8px; box-shadow: 0 2px 8px rgba(0,0,0,0.08); padding: 1.5rem; height: 350px; max-height: 400px; overflow: hidden; }
            .recent-activity { background-color: #fff; border-radius: 8px; box-shadow: 0 2px 8px rgba(0,0,0,0.08); padding: 1.5rem; }
            @media (max-width: 767.98px) { .sidebar { transform: translateX(-260px); transition: transform .25s ease; } .sidebar.collapsed { transform: translateX(0);} .main-content { margin-left: 0 !important; } .main-content.with-sidebar { margin-left: 250px !important; } #sidebarToggle { display: block !important; position: fixed; top:12px; left:12px; z-index:1100; background:white; box-shadow:0 1px 3px rgba(0,0,0,0.1);} }
        </style>

        <!-- 小屏幕侧边栏切换按钮 -->
        <button class="sidebar-toggle btn btn-sm" id="sidebarToggle" style="display:none;">
            <i class="fas fa-bars text-primary"></i>
        </button>

        <!-- 主内容区 -->
        <div class="main-content">
            <div class="row mb-4 g-3">
                <div class="col-md-3">
                    <div class="stats-card">
                        <div class="d-flex align-items-center">
                            <div class="icon bg-success"><i class="fas fa-check-circle"></i></div>
                            <div class="ms-3"><h3 class="mb-0">${availableCount}</h3><p class="text-muted mb-0">可用设备</p></div>
                        </div>
                    </div>
                </div>
                <div class="col-md-3">
                    <div class="stats-card">
                        <div class="d-flex align-items-center">
                            <div class="icon bg-warning"><i class="fas fa-hand-holding"></i></div>
                            <div class="ms-3"><h3 class="mb-0">${borrowedCount}</h3><p class="text-muted mb-0">已借出</p></div>
                        </div>
                    </div>
                </div>
                <div class="col-md-3">
                    <div class="stats-card">
                        <div class="d-flex align-items-center">
                            <div class="icon bg-info"><i class="fas fa-users"></i></div>
                            <div class="ms-3"><h3 class="mb-0">${userCount}</h3><p class="text-muted mb-0">用户总数</p></div>
                        </div>
                    </div>
                </div>
                <div class="col-md-3">
                    <div class="stats-card">
                        <div class="d-flex align-items-center">
                            <div class="icon bg-primary"><i class="fas fa-chart-line"></i></div>
                            <div class="ms-3"><h3 class="mb-0">${monthlyActivityCount}</h3><p class="text-muted mb-0">本月活动</p></div>
                        </div>
                    </div>
                </div>
            </div>

            <div class="row mb-4 g-3">
                <div class="col-md-6">
                    <div class="chart-container">
                        <h5 class="mb-3 text-dark">设备状态分布</h5>
                        <div style="height: calc(100% - 40px);"><canvas id="statusChart"></canvas></div>
                    </div>
                </div>
                <div class="col-md-6">
                    <div class="chart-container">
                        <h5 class="mb-3 text-dark">设备分类统计</h5>
                        <div style="height: calc(100% - 40px);"><canvas id="categoryChart"></canvas></div>
                    </div>
                </div>
            </div>

            <div class="row g-3">
                <div class="col-md-8">
                    <div class="recent-activity">
                        <h5 class="mb-3 text-dark">最近活动</h5>
                        <div class="activity-item"><div class="d-flex align-items-center"><i class="fas fa-plus-circle text-success me-3"></i><div><strong>新增设备</strong> - 戴尔台式机 (OptiPlex 7090)<br><small class="text-muted">2025-10-25 14:30</small></div></div></div>
                        <div class="activity-item"><div class="d-flex align-items-center"><i class="fas fa-hand-holding text-warning me-3"></i><div><strong>设备借用</strong> - 数字示波器被张三借用<br><small class="text-muted">2025-10-24 09:15</small></div></div></div>
                        <div class="activity-item"><div class="d-flex align-items-center"><i class="fas fa-check-circle text-success me-3"></i><div><strong>设备归还</strong> - 函数信号发生器已归还<br><small class="text-muted">2025-10-23 16:45</small></div></div></div>
                        <div class="activity-item"><div class="d-flex align-items-center"><i class="fas fa-user-plus text-info me-3"></i><div><strong>新用户注册</strong> - 李四 (学生)<br><small class="text-muted">2025-10-22 10:20</small></div></div></div>
                    </div>
                </div>
                <div class="col-md-4">
                    <div class="recent-activity">
                        <h5 class="mb-3 text-dark">快速操作</h5>
                        <div class="d-grid gap-2">
                            <a href="${pageContext.request.contextPath}/equipment/add" class="btn btn-primary"><i class="fas fa-plus me-2"></i>添加设备</a>
                            <a href="${pageContext.request.contextPath}/borrow/list" class="btn btn-warning"><i class="fas fa-clipboard-list me-2"></i>审批借用</a>
                            <a href="${pageContext.request.contextPath}/user/add" class="btn btn-success"><i class="fas fa-user-plus me-2"></i>添加用户</a>
                            <a href="${pageContext.request.contextPath}/report/index" class="btn btn-info"><i class="fas fa-chart-bar me-2"></i>查看报表</a>
                        </div>
                    </div>
                </div>
            </div>
        </div>

        <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.1.3/dist/js/bootstrap.bundle.min.js"></script>
        <script src="https://cdn.jsdelivr.net/npm/chart.js@3.9.1/dist/chart.min.js"></script>
        <script>
            document.addEventListener('DOMContentLoaded', function () {
                const statusCtx = document.getElementById('statusChart');
                if (statusCtx) {
                    new Chart(statusCtx, {
                        type: 'doughnut',
                        data: {
                            labels: ['可用','已借出','维护中','已报废'],
                            datasets: [{
                                data: 
                                <c:choose>
                                    <c:when test="${not empty statusCountsJson}">
                                        <c:out value="${statusCountsJson}" escapeXml="false"/>
                                    </c:when>
                                    <c:otherwise>
                                        [${availableCount}, ${borrowedCount}, ${maintenanceCount}, ${scrapedCount}]
                                    </c:otherwise>
                                </c:choose>,
                                backgroundColor: ['#28a745','#ffc107','#17a2b8','#dc3545'],
                                borderWidth: 0,
                                hoverOffset:4
                            }]
                        },
                        options: { responsive:true, maintainAspectRatio:false, cutout:'65%' }
                    });
                }

                const categoryCtx = document.getElementById('categoryChart');
                if (categoryCtx) {
                    new Chart(categoryCtx, {
                        type:'bar',
                        data: {
                            labels: 
                            <c:choose>
                                <c:when test="${not empty categoryLabelsJson}">
                                    <c:out value="${categoryLabelsJson}" escapeXml="false"/>
                                </c:when>
                                <c:otherwise>
                                    ['计算机设备','实验仪器','测量工具','网络设备','办公设备']
                                </c:otherwise>
                            </c:choose>,
                            datasets: [{
                                label:'设备数量',
                                data: 
                                <c:choose>
                                    <c:when test="${not empty categoryCountsJson}">
                                        <c:out value="${categoryCountsJson}" escapeXml="false"/>
                                    </c:when>
                                    <c:otherwise>
                                        [${computerCount}, ${instrumentCount}, ${toolCount}, ${networkCount}, ${officeCount}]
                                    </c:otherwise>
                                </c:choose>,
                                backgroundColor:'#4facfe',
                                borderRadius:5,
                                barPercentage:0.6
                            }]
                        },
                        options: {
                            responsive:true, maintainAspectRatio:false,
                            scales:{ y:{ beginAtZero:true, ticks:{ stepSize:1 }, grid:{ drawBorder:false } }, x:{ grid:{ display:false } } },
                            plugins:{ legend:{ display:false } }
                        }
                    });
                }
            });
        </script>

        <script>
            document.addEventListener('DOMContentLoaded', function () {
                const btn = document.getElementById('sidebarToggle');
                const sidebar = document.querySelector('.sidebar');
                const main = document.querySelector('.main-content');
                if (!btn || !sidebar || !main) return;
                function updateSidebar() { if (window.innerWidth < 768) { btn.style.display='block'; sidebar.classList.remove('collapsed'); main.classList.remove('with-sidebar'); } else { btn.style.display='none'; sidebar.classList.add('collapsed'); main.classList.add('with-sidebar'); } }
                btn.addEventListener('click', function(){ sidebar.classList.toggle('collapsed'); main.classList.toggle('with-sidebar'); });
                window.addEventListener('resize', updateSidebar); updateSidebar();
            });
        </script>

<%@ include file="/WEB-INF/jsp/include/footer.jsp" %>