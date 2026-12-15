<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Complaints &amp; Audit Reports | CashRadar Admin</title>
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
            <h1>Operational Reports &mdash; Complaints &amp; Administrative Activities</h1>
            <p class="page-subtitle">Complaint breakdown by type and status, plus summarized administrative audit activities.</p>
        </div>
        <a href="${pageContext.request.contextPath}/admin/issues" class="btn btn-outline-blue">
            Open Issue Queue
        </a>
    </div>

    <nav class="reports-nav-tabs">
        <a href="${pageContext.request.contextPath}/admin/reports/atms" class="report-tab">ATM Reports (1&ndash;3)</a>
        <a href="${pageContext.request.contextPath}/admin/reports/cash" class="report-tab">Cash Reports (4&ndash;6)</a>
        <a href="${pageContext.request.contextPath}/admin/reports/issues" class="report-tab active-tab">Complaints &amp; Audit Reports (7&ndash;9)</a>
    </nav>

    <section class="kpi-grid">
        <div class="kpi-card">
            <div class="kpi-label">Total Complaints</div>
            <div class="kpi-value"><c:out value="${issueReport.totalComplaints}"/></div>
            <div class="kpi-note">All customer reports</div>
        </div>
        <div class="kpi-card kpi-red">
            <div class="kpi-label">Open Complaints</div>
            <div class="kpi-value"><c:out value="${issueReport.openCount}"/></div>
            <div class="kpi-note">Awaiting triage</div>
        </div>
        <div class="kpi-card kpi-amber">
            <div class="kpi-label">In Progress</div>
            <div class="kpi-value"><c:out value="${issueReport.inProgressCount}"/></div>
            <div class="kpi-note">Under investigation</div>
        </div>
        <div class="kpi-card kpi-green">
            <div class="kpi-label">Resolved</div>
            <div class="kpi-value"><c:out value="${issueReport.resolvedCount}"/></div>
            <div class="kpi-note">Closed with resolution notes</div>
        </div>
    </section>

    <div class="two-col-grid">
        <section class="card">
            <h2 class="card-title">Report 7: Complaints by Type</h2>
            <div class="table-wrapper">
                <table class="data-table">
                    <thead>
                        <tr>
                            <th>Issue Type</th>
                            <th class="num">Complaint Count</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="row" items="${issueReport.byType}">
                            <tr>
                                <td><strong><c:out value="${row.issueType.displayName}"/></strong></td>
                                <td class="num"><c:out value="${row.count}"/></td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
        </section>

        <section class="card">
            <h2 class="card-title">Report 8: Complaints by Status</h2>
            <div class="table-wrapper">
                <table class="data-table">
                    <thead>
                        <tr>
                            <th>Complaint Status</th>
                            <th class="num">Count</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="row" items="${issueReport.byStatus}">
                            <tr>
                                <td>
                                    <c:choose>
                                        <c:when test="${row.status == 'OPEN'}">
                                            <span class="badge badge-open"><c:out value="${row.status.displayName}"/></span>
                                        </c:when>
                                        <c:when test="${row.status == 'IN_PROGRESS'}">
                                            <span class="badge badge-progress"><c:out value="${row.status.displayName}"/></span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="badge badge-resolved"><c:out value="${row.status.displayName}"/></span>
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
        <div class="page-header" style="margin-bottom: 0.75rem;">
            <h2 class="card-title" style="border-bottom: none; margin-bottom: 0; padding-bottom: 0;">
                Report 9: Administrative Activities Summary (<c:out value="${issueReport.totalAuditEvents}"/> Total Events)
            </h2>
            <sec:authorize access="hasRole('SYS_ADMIN')">
                <a href="${pageContext.request.contextPath}/sysadmin/audit-logs" class="btn btn-sm btn-outline-blue">
                    Full Audit Log &rarr;
                </a>
            </sec:authorize>
        </div>

        <c:choose>
            <c:when test="${empty issueReport.auditActivities}">
                <div class="empty-state">No administrative or operational audit events recorded yet.</div>
            </c:when>
            <c:otherwise>
                <div class="table-wrapper">
                    <table class="data-table">
                        <thead>
                            <tr>
                                <th>Entity Type</th>
                                <th>Action</th>
                                <th class="num">Total Events</th>
                                <th>Last Recorded At</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="row" items="${issueReport.auditActivities}">
                                <tr>
                                    <td><span class="badge badge-info"><c:out value="${row.entityType}"/></span></td>
                                    <td><strong><c:out value="${row.action}"/></strong></td>
                                    <td class="num"><c:out value="${row.eventCount}"/></td>
                                    <td><c:out value="${row.formattedLastOccurredAt}"/></td>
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
