<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>ATM Directory Reports | CashRadar Admin</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/issues-reports.css">
</head>
<body>
<header class="topbar">
    <a class="topbar-brand" href="${pageContext.request.contextPath}/">CashRadar Admin</a>
    <nav class="topbar-nav">
        <a href="${pageContext.request.contextPath}/">Home</a>
        <a href="${pageContext.request.contextPath}/admin/atms">ATM Directory</a>
        <a href="${pageContext.request.contextPath}/admin/issues">Issue Queue</a>
        <a href="${pageContext.request.contextPath}/admin/reports/atms" class="active-link">Reports</a>
        <sec:authorize access="hasRole('SYS_ADMIN')">
            <a href="${pageContext.request.contextPath}/sysadmin/audit-logs">Audit Logs</a>
        </sec:authorize>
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
            <h1>Operational Reports &mdash; ATM Distribution</h1>
            <p class="page-subtitle">City-wise, area-wise, and operational status breakdowns across the ATM network.</p>
        </div>
    </div>

    <nav class="reports-nav-tabs">
        <a href="${pageContext.request.contextPath}/admin/reports/atms" class="report-tab active-tab">ATM Reports (1&ndash;3)</a>
        <a href="${pageContext.request.contextPath}/admin/reports/cash" class="report-tab">Cash Reports (4&ndash;6)</a>
        <a href="${pageContext.request.contextPath}/admin/reports/issues" class="report-tab">Complaints &amp; Audit Reports (7&ndash;9)</a>
    </nav>

    <section class="kpi-grid">
        <div class="kpi-card">
            <div class="kpi-label">Total ATMs in Directory</div>
            <div class="kpi-value"><c:out value="${atmReport.totalAtms}"/></div>
            <div class="kpi-note">
                <c:out value="${atmReport.activeDirectoryAtms}"/> active &bull; <c:out value="${atmReport.inactiveDirectoryAtms}"/> deactivated
            </div>
        </div>
        <div class="kpi-card kpi-green">
            <div class="kpi-label">Operational (Active)</div>
            <div class="kpi-value"><c:out value="${atmReport.activeOperationalCount}"/></div>
            <div class="kpi-note">Available to customers</div>
        </div>
        <div class="kpi-card kpi-red">
            <div class="kpi-label">Out of Service</div>
            <div class="kpi-value"><c:out value="${atmReport.outOfServiceCount}"/></div>
            <div class="kpi-note">Requires attention</div>
        </div>
        <div class="kpi-card kpi-amber">
            <div class="kpi-label">Stale / Missing Cash Info</div>
            <div class="kpi-value"><c:out value="${atmReport.staleOrMissingCashCount}"/></div>
            <div class="kpi-note">
                <a href="${pageContext.request.contextPath}/admin/reports/cash" style="color: var(--accent-blue); text-decoration: none;">
                    View Cash Report &rarr;
                </a>
            </div>
        </div>
    </section>

    <div class="two-col-grid">
        <section class="card">
            <h2 class="card-title">Report 1: ATMs by City</h2>
            <c:choose>
                <c:when test="${empty atmReport.byCity}">
                    <div class="empty-state">No ATM records available.</div>
                </c:when>
                <c:otherwise>
                    <div class="table-wrapper">
                        <table class="data-table">
                            <thead>
                                <tr>
                                    <th>City</th>
                                    <th class="num">Total ATMs</th>
                                    <th class="num">Active</th>
                                    <th class="num">Deactivated</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="row" items="${atmReport.byCity}">
                                    <tr>
                                        <td><strong><c:out value="${row.city}"/></strong></td>
                                        <td class="num"><c:out value="${row.totalCount}"/></td>
                                        <td class="num"><c:out value="${row.activeCount}"/></td>
                                        <td class="num"><c:out value="${row.inactiveCount}"/></td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </c:otherwise>
            </c:choose>
        </section>

        <section class="card">
            <h2 class="card-title">Report 3: Active ATMs by Operational Status</h2>
            <div class="table-wrapper">
                <table class="data-table">
                    <thead>
                        <tr>
                            <th>Operational Status</th>
                            <th class="num">Active ATM Count</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="row" items="${atmReport.byOperationalStatus}">
                            <tr>
                                <td>
                                    <c:choose>
                                        <c:when test="${row.status == 'ACTIVE'}">
                                            <span class="badge badge-resolved"><c:out value="${row.status.displayName}"/></span>
                                        </c:when>
                                        <c:when test="${row.status == 'OUT_OF_SERVICE'}">
                                            <span class="badge badge-open"><c:out value="${row.status.displayName}"/></span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="badge badge-progress"><c:out value="${row.status.displayName}"/></span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                                <td class="num"><strong><c:out value="${row.count}"/></strong></td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
        </section>
    </div>

    <section class="card">
        <h2 class="card-title">Report 2: ATMs by Area</h2>
        <c:choose>
            <c:when test="${empty atmReport.byArea}">
                <div class="empty-state">No ATM area data available.</div>
            </c:when>
            <c:otherwise>
                <div class="table-wrapper">
                    <table class="data-table">
                        <thead>
                            <tr>
                                <th>City</th>
                                <th>Area / Locality</th>
                                <th class="num">Total ATMs</th>
                                <th class="num">Active ATMs</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="row" items="${atmReport.byArea}">
                                <tr>
                                    <td><c:out value="${row.city}"/></td>
                                    <td><strong><c:out value="${row.area}"/></strong></td>
                                    <td class="num"><c:out value="${row.totalCount}"/></td>
                                    <td class="num"><c:out value="${row.activeCount}"/></td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:otherwise>
        </c:choose>
    </section>
</main>

<footer class="site-footer">
    CashRadar &mdash; Smart ATM Cash Availability &amp; Locator System
</footer>
</body>
</html>
