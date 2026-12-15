<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Admin Dashboard | CashRadar</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>

<div class="app-shell">
    <jsp:include page="/WEB-INF/views/common/sidebar.jsp">
        <jsp:param name="activePage" value="dashboard"/>
    </jsp:include>

    <main class="main-content">
        <div class="page-header">
            <div>
                <h1>Administrator Dashboard</h1>
                <p class="page-subtitle">Live operational ATM health, cash freshness, complaints, and governance overview.</p>
            </div>
            <div class="actions-cell">
                <a href="${pageContext.request.contextPath}/admin/atms/new" class="btn btn-primary btn-sm">+ Add ATM</a>
                <a href="${pageContext.request.contextPath}/admin/issues" class="btn btn-secondary btn-sm">Issue Queue</a>
            </div>
        </div>

        <jsp:include page="/WEB-INF/views/common/alerts.jsp"/>

        <h2 class="section-heading">Operations Overview</h2>
        <section class="kpi-grid">
            <div class="kpi-card">
                <div class="kpi-label">Total ATMs</div>
                <div class="kpi-value"><c:out value="${summary.totalAtms}"/></div>
                <div class="kpi-note">
                    <c:out value="${summary.activeDirectoryAtms}"/> active &bull;
                    <c:out value="${summary.inactiveDirectoryAtms}"/> deactivated
                </div>
            </div>

            <div class="kpi-card kpi-green">
                <div class="kpi-label">Active ATMs</div>
                <div class="kpi-value"><c:out value="${summary.activeAtms}"/></div>
                <div class="kpi-note">Operational &amp; visible to customers</div>
            </div>

            <div class="kpi-card kpi-red">
                <div class="kpi-label">Out-of-Service ATMs</div>
                <div class="kpi-value"><c:out value="${summary.outOfServiceAtms}"/></div>
                <div class="kpi-note">Active directory ATMs out of service</div>
            </div>

            <div class="kpi-card kpi-amber">
                <div class="kpi-label">Temporarily Closed</div>
                <div class="kpi-value"><c:out value="${summary.temporarilyClosedAtms}"/></div>
                <div class="kpi-note">Active directory ATMs temporarily closed</div>
            </div>

            <div class="kpi-card kpi-amber">
                <div class="kpi-label">Stale Cash Updates</div>
                <div class="kpi-value"><c:out value="${summary.staleCashUpdatesCount}"/></div>
                <div class="kpi-note">
                    Older than <c:out value="${summary.freshnessHours}"/>h &bull;
                    <c:out value="${summary.missingCashUpdatesCount}"/> with no update
                </div>
            </div>

            <div class="kpi-card kpi-blue">
                <div class="kpi-label">Open Complaints</div>
                <div class="kpi-value"><c:out value="${summary.openComplaintsCount}"/></div>
                <div class="kpi-note">
                    <c:out value="${summary.inProgressComplaintsCount}"/> in progress &bull;
                    <c:out value="${summary.resolvedComplaintsCount}"/> resolved
                </div>
            </div>
        </section>

        <section class="card">
            <div class="card-header-row">
                <h2 class="card-title">Recent Cash Updates</h2>
                <a href="${pageContext.request.contextPath}/admin/reports/cash" class="link-blue">View Full Cash Report &rarr;</a>
            </div>

            <c:choose>
                <c:when test="${empty summary.recentCashUpdates}">
                    <div class="empty-state">No cash availability updates have been recorded yet.</div>
                </c:when>
                <c:otherwise>
                    <div class="table-wrapper">
                        <table class="data-table">
                            <thead>
                                <tr>
                                    <th>ATM</th>
                                    <th>Branch</th>
                                    <th class="num">Total Estimated Cash</th>
                                    <th>Last Updated</th>
                                    <th>Freshness</th>
                                    <th>Updated By</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="row" items="${summary.recentCashUpdates}">
                                    <tr>
                                        <td>
                                            <a href="${pageContext.request.contextPath}/admin/cash/history/${row.atmId}" class="link-blue">
                                                <c:out value="${row.atmCode}"/>
                                            </a>
                                            <span class="subtext">ID #<c:out value="${row.atmId}"/></span>
                                        </td>
                                        <td><c:out value="${row.branchName}"/></td>
                                        <td class="num">
                                            <c:choose>
                                                <c:when test="${row.totalEstimatedCash != null}">
                                                    <strong>&#8377;<fmt:formatNumber value="${row.totalEstimatedCash}" type="number" maxFractionDigits="0"/></strong>
                                                </c:when>
                                                <c:otherwise>
                                                    <span class="subtext">Not Available</span>
                                                </c:otherwise>
                                            </c:choose>
                                        </td>
                                        <td style="white-space: nowrap;"><c:out value="${row.formattedUpdateTime}"/></td>
                                        <td>
                                            <jsp:include page="/WEB-INF/views/common/freshness-badge.jsp">
                                                <jsp:param name="status" value="${row.freshnessStatus}"/>
                                            </jsp:include>
                                        </td>
                                        <td><c:out value="${row.updatedByName}"/></td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </c:otherwise>
            </c:choose>
        </section>

        <sec:authorize access="hasRole('SYS_ADMIN')">
            <h2 class="section-heading">System Administration Overview</h2>
            <section class="kpi-grid">
                <div class="kpi-card">
                    <div class="kpi-label">Total Users</div>
                    <div class="kpi-value"><c:out value="${summary.totalUsers}"/></div>
                    <div class="kpi-note">
                        <a href="${pageContext.request.contextPath}/sysadmin/users">Manage Users &rarr;</a>
                    </div>
                </div>

                <div class="kpi-card kpi-blue">
                    <div class="kpi-label">Customer Accounts</div>
                    <div class="kpi-value"><c:out value="${summary.customerAccountsCount}"/></div>
                    <div class="kpi-note">Registered customer accounts</div>
                </div>

                <div class="kpi-card kpi-green">
                    <div class="kpi-label">Admin Accounts</div>
                    <div class="kpi-value"><c:out value="${summary.adminAccountsCount}"/></div>
                    <div class="kpi-note">
                        <c:out value="${summary.opsAdminCount}"/> Ops Admin &bull;
                        <c:out value="${summary.sysAdminCount}"/> Sys Admin
                    </div>
                </div>
            </section>

            <section class="card">
                <div class="card-header-row">
                    <h2 class="card-title">Recent Audit Activities</h2>
                    <a href="${pageContext.request.contextPath}/sysadmin/audit-logs" class="link-blue">View All Audit Logs &rarr;</a>
                </div>

                <c:choose>
                    <c:when test="${empty summary.recentAuditActivities}">
                        <div class="empty-state">No administrative audit entries recorded yet.</div>
                    </c:when>
                    <c:otherwise>
                        <div class="table-wrapper">
                            <table class="data-table">
                                <thead>
                                    <tr>
                                        <th>Timestamp</th>
                                        <th>Actor</th>
                                        <th>Action</th>
                                        <th>Entity</th>
                                        <th>Details</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:forEach var="audit" items="${summary.recentAuditActivities}">
                                        <tr>
                                            <td style="white-space: nowrap;"><c:out value="${audit.formattedCreatedAt}"/></td>
                                            <td>
                                                <strong><c:out value="${audit.actorName}"/></strong>
                                                <c:if test="${not audit.systemGenerated}">
                                                    <span class="subtext"><c:out value="${audit.actorEmail}"/></span>
                                                </c:if>
                                            </td>
                                            <td><span class="badge badge-info"><c:out value="${audit.action}"/></span></td>
                                            <td>
                                                <strong><c:out value="${audit.entityType}"/></strong>
                                                <c:if test="${audit.entityId != null}">
                                                    <span class="subtext">ID #<c:out value="${audit.entityId}"/></span>
                                                </c:if>
                                            </td>
                                            <td><c:out value="${audit.details}"/></td>
                                        </tr>
                                    </c:forEach>
                                </tbody>
                            </table>
                        </div>
                    </c:otherwise>
                </c:choose>
            </section>
        </sec:authorize>
    </main>
</div>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
</body>
</html>
