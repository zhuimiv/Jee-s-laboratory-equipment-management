<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<c:set var="pageTitle" value="添加设备" />
<%@ include file="/WEB-INF/jsp/include/header.jsp" %>
<%@ include file="/WEB-INF/jsp/include/sidebar.jsp" %>

    <!-- 主内容区 -->
    <div class="main-content">
        <!-- 页面标题 -->
        <div class="d-flex justify-content-between align-items-center mb-4">
            <h2>添加设备</h2>
            <div>
                <a href="${pageContext.request.contextPath}/equipment/list" 
                   class="btn btn-secondary">
                    <i class="fas fa-arrow-left me-2"></i>返回列表
                </a>
            </div>
        </div>

        <!-- 消息提示 -->
        <c:if test="${not empty error}">
            <div class="alert alert-danger alert-dismissible fade show" role="alert">
                <i class="fas fa-exclamation-circle me-2"></i>${error}
                <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
            </div>
        </c:if>

        <!-- 表单 -->
        <div class="form-container">
        <form method="post" action="${pageContext.request.contextPath}/equipment/add">
                
                <div class="row">
                    <div class="col-md-6">
                        <div class="mb-3">
                            <label for="equipmentName" class="form-label">
                                <i class="fas fa-tag me-2"></i>设备名称 <span class="text-danger">*</span>
                            </label>
                            <input type="text" class="form-control" id="equipmentName" name="equipmentName" 
                                   value="${equipment.equipmentName}" required>
                        </div>
                    </div>
                    
                    <div class="col-md-6">
                        <div class="mb-3">
                            <label for="model" class="form-label">
                                <i class="fas fa-cog me-2"></i>型号 <span class="text-danger">*</span>
                            </label>
                            <input type="text" class="form-control" id="model" name="model" 
                                   value="${equipment.model}" required>
                        </div>
                    </div>
                </div>

                <div class="row">
                    <div class="col-md-6">
                        <div class="mb-3">
                            <label for="categoryId" class="form-label">
                                <i class="fas fa-folder me-2"></i>设备分类 <span class="text-danger">*</span>
                            </label>
                            <select class="form-select" id="categoryId" name="categoryId" required>
                                <option value="">请选择分类</option>
                                <option value="1" ${equipment.categoryId == 1 ? 'selected' : ''}>计算机设备</option>
                                <option value="2" ${equipment.categoryId == 2 ? 'selected' : ''}>实验仪器</option>
                                <option value="3" ${equipment.categoryId == 3 ? 'selected' : ''}>测量工具</option>
                                <option value="4" ${equipment.categoryId == 4 ? 'selected' : ''}>网络设备</option>
                                <option value="5" ${equipment.categoryId == 5 ? 'selected' : ''}>办公设备</option>
                            </select>
                        </div>
                    </div>
                    
                    <div class="col-md-6">
                        <div class="mb-3">
                            <label for="price" class="form-label">
                                <i class="fas fa-dollar-sign me-2"></i>价格(元) <span class="text-danger">*</span>
                            </label>
                            <input type="number" class="form-control" id="price" name="price" 
                                   step="0.01" min="0" value="${equipment.price}" required>
                        </div>
                    </div>
                </div>

                <div class="row">
                    <div class="col-md-6">
                        <div class="mb-3">
                            <label for="purchaseDate" class="form-label">
                                <i class="fas fa-calendar me-2"></i>采购日期 <span class="text-danger">*</span>
                            </label>
                            <input type="date" class="form-control" id="purchaseDate" name="purchaseDate" 
                                   value="${equipment.purchaseDate}" required>
                        </div>
                    </div>
                    
                    <div class="col-md-6">
                        <div class="mb-3">
                            <label for="manufacturer" class="form-label">
                                <i class="fas fa-industry me-2"></i>制造商 <span class="text-danger">*</span>
                            </label>
                            <input type="text" class="form-control" id="manufacturer" name="manufacturer" 
                                   value="${equipment.manufacturer}" required>
                        </div>
                    </div>
                </div>

                <div class="row">
                    <div class="col-md-6">
                        <div class="mb-3">
                            <label for="serialNumber" class="form-label">
                                <i class="fas fa-barcode me-2"></i>序列号 <span class="text-danger">*</span>
                            </label>
                            <input type="text" class="form-control" id="serialNumber" name="serialNumber" 
                                   value="${equipment.serialNumber}" required>
                        </div>
                    </div>
                    
                    <div class="col-md-6">
                        <div class="mb-3">
                            <label for="location" class="form-label">
                                <i class="fas fa-map-marker-alt me-2"></i>存放位置 <span class="text-danger">*</span>
                            </label>
                            <input type="text" class="form-control" id="location" name="location" 
                                   value="${equipment.location}" required>
                        </div>
                    </div>
                </div>

                <div class="mb-3">
                    <label for="specification" class="form-label">
                        <i class="fas fa-list me-2"></i>规格参数
                    </label>
                    <textarea class="form-control" id="specification" name="specification" 
                              rows="3" placeholder="请输入设备的详细规格参数">${equipment.specification}</textarea>
                </div>

                <div class="mb-3">
                    <label for="description" class="form-label">
                        <i class="fas fa-info-circle me-2"></i>设备描述
                    </label>
                    <textarea class="form-control" id="description" name="description" 
                              rows="3" placeholder="请输入设备的详细描述信息">${equipment.description}</textarea>
                </div>

                <div class="d-flex justify-content-end">
                    <button type="reset" class="btn btn-secondary me-2">
                        <i class="fas fa-undo me-2"></i>重置
                    </button>
                    <button type="submit" class="btn btn-primary">
                        <i class="fas fa-save me-2"></i>保存设备
                    </button>
                </div>
            </form>
        </div>
    </div>

    <script>
        // 表单验证
        document.querySelector('form').addEventListener('submit', function(e) {
            const requiredFields = ['equipmentName', 'model', 'categoryId', 'price', 
                                  'purchaseDate', 'manufacturer', 'serialNumber', 'location'];
            
            for (let field of requiredFields) {
                const input = document.getElementById(field);
                if (!input.value.trim()) {
                    e.preventDefault();
                    input.focus();
                    input.classList.add('is-invalid');
                    return false;
                }
            }
        });

        // 移除无效状态
        document.querySelectorAll('input, select, textarea').forEach(input => {
            input.addEventListener('input', function() {
                this.classList.remove('is-invalid');
            });
        });

        // 设置默认日期为今天
        document.getElementById('purchaseDate').valueAsDate = new Date();
    </script>
    <%@ include file="/WEB-INF/jsp/include/footer.jsp" %>