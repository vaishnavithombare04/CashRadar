<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>ATM Master Directory | CashRadar</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/atm.css">
</head>
<body>
<header class="topbar">
    <a class="topbar-brand" href="${pageContext.request.contextPath}/">CashRadar Admin</a>
    <nav class="topbar-nav">
        <a href="${pageContext.request.contextPath}/">Find ATMs</a>
        <a href="${pageContext.request.contextPath}/admin/dashboard">Dashboard</a>
        <a href="${pageContext.request.contextPath}/admin/atms">ATM Directory</a>
        <a href="${pageContext.request.contextPath}/admin/issues">Issues</a>
        <a href="${pageContext.request.contextPath}/admin/reports/atms">Reports</a>
        <sec:authorize access="isAuthenticated()">
            <form method="post" action="${pageContext.request.contextPath}/logout" style="display:inline;">
                <sec:csrfInput/>
                <button type="submit" class="btn-logout">Sign Out</button>
            </form>
        </sec:authorize>
    </nav>
</header>

<main class="page-container">
    <div class="page-header">
        <div>
            <h1>ATM Master Management</h1>
            <p class="page-subtitle">Maintain ATM directory records, operational statuses, and soft activation states.</p>
        </div>
        <a href="${pageContext.request.contextPath}/admin/atms/new" class="btn btn-primary">+ Add New ATM</a>
    </div>

    <c:if test="${not empty successMessage}">
        <div class="alert alert-success"><c:out value="${successMessage}"/></div>
    </c:if>

    <c:if test="${not empty errorMessage}">
        <div class="alert alert-error"><c:out value="${errorMessage}"/></div>
    </c:if>

    <section class="card">
        <c:choose>
            <c:when test="${empty atms}">
                <div class="empty-state">
                    <p>No ATM records found in the directory yet.</p>
                    <p style="margin-top: 0.75rem;">
                        <a href="${pageContext.request.contextPath}/admin/atms/new" class="btn btn-primary">Add First ATM</a>
                    </p>
                </div>
            </c:when>
            <c:otherwise>
                <div class="table-wrapper">
                    <table class="data-table">
                        <thead>
                            <tr>
                                <th>ATM Code</th>
                                <th>Branch &amp; Address</th>
                                <th>Location</th>
                                <th>PIN Code</th>
                                <th>Operational Status</th>
                                <th>Directory Flag</th>
                                <th>Actions</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="atm" items="${atms}">
                                <tr class="${atm.active ? '' : 'row-inactive'}">
                                    <td>
                                        <strong><c:out value="${atm.atmCode}"/></strong>
                                        <c:if test="${not empty atm.contactDetails}">
                                            <span class="subtext"><c:out value="${atm.contactDetails}"/></span>
                                        </c:if>
                                    </td>
                                    <td>
                                        <c:out value="${atm.branchName}"/>
                                        <span class="subtext"><c:out value="${atm.addressLine}"/></span>
                                    </td>
                                    <td>
                                        <c:out value="${atm.area}"/>, <c:out value="${atm.city}"/>
                                        <span class="subtext"><c:out value="${atm.state}"/></span>
                                    </td>
                                    <td><c:out value="${atm.pinCode}"/></td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${atm.operationalStatus == 'ACTIVE'}">
                                                <span class="badge badge-active">Active</span>
                                            </c:when>
                                            <c:when test="${atm.operationalStatus == 'OUT_OF_SERVICE'}">
                                                <span class="badge badge-danger">Out of Service</span>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="badge badge-warning">Temporarily Closed</span>
                                            </c:otherwise>
                                        </c:choose>

                                        <form method="post"
                                              action="${pageContext.request.contextPath}/admin/atms/${atm.atmId}/status"
                                              class="inline-form"
                                              style="margin-top: 0.35rem; display: flex;">
                                            <sec:csrfInput/>
                                            <select name="operationalStatus" class="status-select" aria-label="Change status">
                                                <c:forEach var="st" items="${statuses}">
                                                    <option value="${st}" ${st == atm.operationalStatus ? 'selected' : ''}>
                                                        <c:out value="${st.displayName}"/>
                                                    </option>
                                                </c:forEach>
                                            </select>
                                            <button type="submit" class="btn btn-secondary btn-sm">Set</button>
                                        </form>
                                    </td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${atm.active}">
                                                <span class="badge badge-active">Active</span>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="badge badge-muted">Inactive</span>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td>
                                        <div class="actions-cell">
                                            <a href="${pageContext.request.contextPath}/admin/atms/edit/${atm.atmId}"
                                               class="btn btn-secondary btn-sm">Edit</a>
                                            <a href="${pageContext.request.contextPath}/admin/cash/update/${atm.atmId}"
                                               class="btn btn-secondary btn-sm">Update Cash</a>
                                            <a href="${pageContext.request.contextPath}/admin/cash/history/${atm.atmId}"
                                               class="btn btn-secondary btn-sm">Cash History</a>

                                            <form method="post"
                                                  action="${pageContext.request.contextPath}/admin/atms/toggle/${atm.atmId}"
                                                  class="inline-form">
                                                <sec:csrfInput/>
                                                <c:choose>
                                                    <c:when test="${atm.active}">
                                                        <button type="submit"
                                                                class="btn btn-danger-outline btn-sm"
                                                                data-atm-code="<c:out value='${atm.atmCode}'/>"
                                                                onclick="return confirm('Deactivate ATM ' + this.dataset.atmCode + '? Historical cash updates and logs will be preserved.');">
                                                            Deactivate
                                                        </button>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <button type="submit" class="btn btn-success-outline btn-sm">
                                                            Activate
                                                        </button>
                                                    </c:otherwise>
                                                </c:choose>
                                            </form>
                                        </div>
                                    </td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:otherwise>
        </c:choose>
    </section>
</main>
</body>
</html>
