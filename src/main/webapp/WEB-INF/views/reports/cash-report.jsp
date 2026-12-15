<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Cash Availability Reports | CashRadar Admin</title>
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
            <h1>Operational Reports &mdash; Cash Availability</h1>
            <p class="page-subtitle">
                Freshness threshold: <c:out value="${cashReport.freshnessHours}"/> hours. All figures represent estimated cash.
            </p>
        </div>
    </div>

    <nav class="reports-nav-tabs">
        <a href="${pageContext.request.contextPath}/admin/reports/atms" class="report-tab">ATM Reports (1&ndash;3)</a>
        <a href="${pageContext.request.contextPath}/admin/reports/cash" class="report-tab active-tab">Cash Reports (4&ndash;6)</a>
        <a href="${pageContext.request.contextPath}/admin/reports/issues" class="report-tab">Complaints &amp; Audit Reports (7&ndash;9)</a>
    </nav>

    <section class="kpi-grid">
        <div class="kpi-card kpi-blue">
            <div class="kpi-label">Total Estimated Cash (Active ATMs)</div>
            <div class="kpi-value">
                &#8377;<fmt:formatNumber value="${cashReport.totalEstimatedCashAcrossAtms}" type="number" maxFractionDigits="0"/>
            </div>
            <div class="kpi-note">Across <c:out value="${cashReport.totalActiveAtms}"/> active ATMs</div>
        </div>
        <div class="kpi-card kpi-green">
            <div class="kpi-label">Recently Updated</div>
            <div class="kpi-value"><c:out value="${cashReport.recentlyUpdatedCount}"/></div>
            <div class="kpi-note">Within <c:out value="${cashReport.freshnessHours}"/> hours</div>
        </div>
        <div class="kpi-card kpi-amber">
            <div class="kpi-label">Outdated Cash Updates</div>
            <div class="kpi-value"><c:out value="${cashReport.outdatedCount}"/></div>
            <div class="kpi-note">Older than <c:out value="${cashReport.freshnessHours}"/> hours</div>
        </div>
        <div class="kpi-card kpi-red">
            <div class="kpi-label">Missing Cash Updates</div>
            <div class="kpi-value"><c:out value="${cashReport.missingUpdateCount}"/></div>
            <div class="kpi-note">No update recorded yet</div>
        </div>
    </section>

    <div class="two-col-grid">
        <section class="card">
            <h2 class="card-title">Report 4: ATMs with Outdated or Missing Cash Info</h2>
            <c:choose>
                <c:when test="${empty cashReport.staleOrMissingAtms}">
                    <div class="empty-state">All active ATMs have recently updated cash estimates.</div>
                </c:when>
                <c:otherwise>
                    <div class="table-wrapper">
                        <table class="data-table">
                            <thead>
                                <tr>
                                    <th>ATM</th>
                                    <th>Location</th>
                                    <th>Last Updated</th>
                                    <th>Freshness</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="row" items="${cashReport.staleOrMissingAtms}">
                                    <tr>
                                        <td>
                                            <strong><c:out value="${row.atmCode}"/></strong><br>
                                            <span style="font-size: 0.8rem; color: var(--text-muted);"><c:out value="${row.branchName}"/></span>
                                        </td>
                                        <td><c:out value="${row.area}"/>, <c:out value="${row.city}"/></td>
                                        <td><c:out value="${row.formattedLastUpdated}"/></td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${row.freshnessStatus == 'OUTDATED'}">
                                                    <span class="badge badge-progress"><c:out value="${row.freshnessStatus.displayLabel}"/></span>
                                                </c:when>
                                                <c:otherwise>
                                                    <span class="badge badge-open">No Update Recorded</span>
                                                </c:otherwise>
                                            </c:choose>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </c:otherwise>
            </c:choose>
        </section>

        <section class="card">
            <h2 class="card-title">Report 6: Estimated Cash by Denomination (Latest Snapshot)</h2>
            <c:choose>
                <c:when test="${empty cashReport.cashByDenomination}">
                    <div class="empty-state">No denomination breakdown data recorded yet.</div>
                </c:when>
                <c:otherwise>
                    <div class="table-wrapper">
                        <table class="data-table">
                            <thead>
                                <tr>
                                    <th>Denomination</th>
                                    <th class="num">Total Note Count</th>
                                    <th class="num">Estimated Amount</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="row" items="${cashReport.cashByDenomination}">
                                    <tr>
                                        <td><strong>&#8377;<c:out value="${row.denominationValue}"/></strong></td>
                                        <td class="num"><fmt:formatNumber value="${row.totalNoteCount}" type="number"/></td>
                                        <td class="num">
                                            <strong>&#8377;<fmt:formatNumber value="${row.totalEstimatedAmount}" type="number" maxFractionDigits="0"/></strong>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </c:otherwise>
            </c:choose>
        </section>
    </div>

    <section class="card">
        <h2 class="card-title">Report 5: Cash Estimates by ATM</h2>
        <c:choose>
            <c:when test="${empty cashReport.cashByAtm}">
                <div class="empty-state">No active ATMs found.</div>
            </c:when>
            <c:otherwise>
                <div class="table-wrapper">
                    <table class="data-table">
                        <thead>
                            <tr>
                                <th>ATM Code</th>
                                <th>Branch &amp; Location</th>
                                <th>Status</th>
                                <th class="num">Estimated Cash</th>
                                <th>Last Updated</th>
                                <th>Freshness</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="row" items="${cashReport.cashByAtm}">
                                <tr>
                                    <td><span class="ref-code"><c:out value="${row.atmCode}"/></span></td>
                                    <td>
                                        <strong><c:out value="${row.branchName}"/></strong><br>
                                        <span style="font-size: 0.8rem; color: var(--text-muted);">
                                            <c:out value="${row.area}"/>, <c:out value="${row.city}"/>
                                        </span>
                                    </td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${row.operationalStatus == 'ACTIVE'}">
                                                <span class="badge badge-resolved">Active</span>
                                            </c:when>
                                            <c:when test="${row.operationalStatus == 'OUT_OF_SERVICE'}">
                                                <span class="badge badge-open">Out of Service</span>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="badge badge-progress">Temporarily Closed</span>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td class="num">
                                        <c:choose>
                                            <c:when test="${row.estimatedCash != null}">
                                                <strong>&#8377;<fmt:formatNumber value="${row.estimatedCash}" type="number" maxFractionDigits="0"/></strong>
                                            </c:when>
                                            <c:otherwise>
                                                <span style="color: var(--error-text); font-weight: 600;">Not Available</span>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td><c:out value="${row.formattedLastUpdated}"/></td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${row.freshnessStatus == 'RECENTLY_UPDATED'}">
                                                <span class="badge badge-resolved"><c:out value="${row.freshnessStatus.displayLabel}"/></span>
                                            </c:when>
                                            <c:when test="${row.freshnessStatus == 'OUTDATED'}">
                                                <span class="badge badge-progress"><c:out value="${row.freshnessStatus.displayLabel}"/></span>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="badge badge-neutral">Not Available</span>
                                            </c:otherwise>
                                        </c:choose>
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

<footer class="site-footer">
    CashRadar &mdash; Smart ATM Cash Availability &amp; Locator System
</footer>
</body>
</html>
