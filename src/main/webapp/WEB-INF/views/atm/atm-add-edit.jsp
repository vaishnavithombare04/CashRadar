<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>${isEdit ? 'Edit ATM' : 'Add New ATM'} | CashRadar</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/atm.css">
</head>
<body>
<header class="topbar">
    <a class="topbar-brand" href="${pageContext.request.contextPath}/">CashRadar Admin</a>
    <nav class="topbar-nav">
        <a href="${pageContext.request.contextPath}/">Home</a>
        <a href="${pageContext.request.contextPath}/admin/atms">ATM Directory</a>
        <sec:authorize access="isAuthenticated()">
            <form method="post" action="${pageContext.request.contextPath}/logout" style="display:inline;">
                <sec:csrfInput/>
                <button type="submit" class="btn-logout">Sign Out</button>
            </form>
        </sec:authorize>
    </nav>
</header>

<main class="page-container">
    <div class="page-header form-card" style="margin-bottom: 1.25rem;">
        <div>
            <h1>
                <c:choose>
                    <c:when test="${isEdit}">
                        Edit ATM — <c:out value="${atmForm.atmCode}"/>
                    </c:when>
                    <c:otherwise>
                        Add New ATM
                    </c:otherwise>
                </c:choose>
            </h1>
            <p class="page-subtitle">Enter accurate branch, location, PIN code, and operational status details.</p>
        </div>
        <a href="${pageContext.request.contextPath}/admin/atms" class="btn btn-secondary">Back to Directory</a>
    </div>

    <section class="card form-card">
        <c:choose>
            <c:when test="${isEdit}">
                <c:set var="formAction" value="${pageContext.request.contextPath}/admin/atms/edit/${atmForm.atmId}"/>
            </c:when>
            <c:otherwise>
                <c:set var="formAction" value="${pageContext.request.contextPath}/admin/atms/new"/>
            </c:otherwise>
        </c:choose>

        <form:form method="post" action="${formAction}" modelAttribute="atmForm">
            <div class="form-grid">
                <div class="form-group">
                    <label for="atmCode">ATM Code *</label>
                    <form:input path="atmCode" id="atmCode" cssClass="form-control" placeholder="e.g. ATM-MUM-001"/>
                    <form:errors path="atmCode" cssClass="field-error"/>
                </div>

                <div class="form-group">
                    <label for="branchName">Branch Name *</label>
                    <form:input path="branchName" id="branchName" cssClass="form-control" placeholder="e.g. Andheri West Main Branch"/>
                    <form:errors path="branchName" cssClass="field-error"/>
                </div>

                <div class="form-group form-group-full">
                    <label for="addressLine">Address Line *</label>
                    <form:input path="addressLine" id="addressLine" cssClass="form-control" placeholder="Shop 4, Ground Floor, SV Road"/>
                    <form:errors path="addressLine" cssClass="field-error"/>
                </div>

                <div class="form-group">
                    <label for="area">Area / Locality *</label>
                    <form:input path="area" id="area" cssClass="form-control" placeholder="e.g. Andheri West"/>
                    <form:errors path="area" cssClass="field-error"/>
                </div>

                <div class="form-group">
                    <label for="city">City *</label>
                    <form:input path="city" id="city" cssClass="form-control" placeholder="e.g. Mumbai"/>
                    <form:errors path="city" cssClass="field-error"/>
                </div>

                <div class="form-group">
                    <label for="state">State *</label>
                    <form:input path="state" id="state" cssClass="form-control" placeholder="e.g. Maharashtra"/>
                    <form:errors path="state" cssClass="field-error"/>
                </div>

                <div class="form-group">
                    <label for="pinCode">PIN Code (6 Digits) *</label>
                    <form:input path="pinCode" id="pinCode" cssClass="form-control" maxlength="6" placeholder="e.g. 400058"/>
                    <form:errors path="pinCode" cssClass="field-error"/>
                </div>

                <div class="form-group">
                    <label for="operationalStatus">Operational Status *</label>
                    <form:select path="operationalStatus" id="operationalStatus" cssClass="form-control">
                        <form:options items="${statuses}" itemLabel="displayName"/>
                    </form:select>
                    <form:errors path="operationalStatus" cssClass="field-error"/>
                </div>

                <div class="form-group">
                    <label for="contactDetails">Contact Details</label>
                    <form:input path="contactDetails" id="contactDetails" cssClass="form-control" placeholder="e.g. +91-22-26701234"/>
                    <form:errors path="contactDetails" cssClass="field-error"/>
                </div>

                <c:if test="${not empty allServices}">
                    <div class="form-group form-group-full">
                        <label>Supported ATM Services</label>
                        <div style="display: flex; flex-wrap: wrap; gap: 0.75rem 1.25rem; padding: 0.65rem 0.85rem; border: 1px solid var(--border-color); border-radius: 6px; background: #f9fafb;">
                            <c:forEach var="svc" items="${allServices}">
                                <label style="display: inline-flex; align-items: center; gap: 0.4rem; font-weight: 500; margin: 0; cursor: pointer;">
                                    <form:checkbox path="serviceIds" value="${svc.serviceId}"/>
                                    <span><c:out value="${svc.serviceName}"/></span>
                                </label>
                            </c:forEach>
                        </div>
                    </div>
                </c:if>
            </div>

            <div class="form-actions">
                <a href="${pageContext.request.contextPath}/admin/atms" class="btn btn-secondary">Cancel</a>
                <button type="submit" class="btn btn-primary">
                    ${isEdit ? 'Save Changes' : 'Create ATM'}
                </button>
            </div>
        </form:form>
    </section>
</main>
</body>
</html>
