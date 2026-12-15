<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>My Complaints | CashRadar</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/issues-reports.css">
</head>
<body>
<header class="topbar">
    <a class="topbar-brand" href="${pageContext.request.contextPath}/">CashRadar</a>
    <nav class="topbar-nav">
        <a href="${pageContext.request.contextPath}/">Find ATMs</a>
        <a href="${pageContext.request.contextPath}/issues/report">Report Issue</a>
        <a href="${pageContext.request.contextPath}/issues/my" class="active-link">My Complaints</a>
        <sec:authorize access="isAuthenticated()">
            <span class="nav-user-pill"><sec:authentication property="name"/></span>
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
            <h1>My Submitted Complaints</h1>
            <p class="page-subtitle">Track status updates and resolution notes for your reported ATM issues.</p>
        </div>
        <a href="${pageContext.request.contextPath}/issues/report" class="btn btn-primary">+ Report New Issue</a>
    </div>

    <c:if test="${not empty successMessage}">
        <div class="alert alert-success"><c:out value="${successMessage}"/></div>
    </c:if>

    <c:if test="${not empty errorMessage}">
        <div class="alert alert-error"><c:out value="${errorMessage}"/></div>
    </c:if>

    <c:if test="${not empty selectedIssue}">
        <section class="card">
            <div class="page-header" style="margin-bottom: 0.85rem;">
                <div>
                    <span class="ref-code"><c:out value="${selectedIssue.referenceNumber}"/></span>
                    <h2 style="color: var(--navy-primary); font-size: 1.2rem; margin-top: 0.35rem;">
                        <c:out value="${selectedIssue.atmCode}"/> &mdash; <c:out value="${selectedIssue.branchName}"/>
                    </h2>
                </div>
                <div>
                    <c:choose>
                        <c:when test="${selectedIssue.status == 'OPEN'}">
                            <span class="badge badge-open">Open</span>
                        </c:when>
                        <c:when test="${selectedIssue.status == 'IN_PROGRESS'}">
                            <span class="badge badge-progress">In Progress</span>
                        </c:when>
                        <c:otherwise>
                            <span class="badge badge-resolved">Resolved</span>
                        </c:otherwise>
                    </c:choose>
                </div>
            </div>

            <div class="detail-meta-grid">
                <div>
                    <div class="meta-label">Issue Type</div>
                    <div class="meta-value"><c:out value="${selectedIssue.issueType.displayName}"/></div>
                </div>
                <div>
                    <div class="meta-label">ATM Location</div>
                    <div class="meta-value"><c:out value="${selectedIssue.atmLocation}"/></div>
                </div>
                <div>
                    <div class="meta-label">Submitted On</div>
                    <div class="meta-value"><c:out value="${selectedIssue.formattedCreatedAt}"/></div>
                </div>
                <div>
                    <div class="meta-label">Resolved On</div>
                    <div class="meta-value"><c:out value="${selectedIssue.formattedResolvedAt}"/></div>
                </div>
            </div>

            <div style="margin-bottom: 1rem;">
                <div class="meta-label">Description</div>
                <div class="meta-value"><c:out value="${selectedIssue.description}"/></div>
            </div>

            <c:if test="${not empty selectedIssue.resolutionNotes}">
                <div class="alert alert-success" style="margin-bottom: 1rem;">
                    <strong>Resolution Notes:</strong> <c:out value="${selectedIssue.resolutionNotes}"/>
                </div>
            </c:if>

            <c:if test="${not empty selectedIssue.history}">
                <h3 class="card-title" style="font-size: 1rem;">Status History</h3>
                <ul class="timeline-list">
                    <c:forEach var="item" items="${selectedIssue.history}">
                        <li class="timeline-item">
                            <div class="timeline-header">
                                <c:choose>
                                    <c:when test="${item.oldStatus != null}">
                                        <c:out value="${item.oldStatus.displayName}"/> &rarr; <c:out value="${item.newStatus.displayName}"/>
                                    </c:when>
                                    <c:otherwise>
                                        Created as <c:out value="${item.newStatus.displayName}"/>
                                    </c:otherwise>
                                </c:choose>
                            </div>
                            <div class="timeline-meta">
                                <c:out value="${item.formattedChangedAt}"/> &bull; By <c:out value="${item.changedByName}"/>
                            </div>
                            <c:if test="${not empty item.notes}">
                                <div class="timeline-notes"><c:out value="${item.notes}"/></div>
                            </c:if>
                        </li>
                    </c:forEach>
                </ul>
            </c:if>
        </section>
    </c:if>

    <section class="card">
        <h2 class="card-title">Complaint History</h2>
        <c:choose>
            <c:when test="${empty issues}">
                <div class="empty-state">
                    <p>You have not submitted any ATM complaints yet.</p>
                    <p style="margin-top: 0.75rem;">
                        <a href="${pageContext.request.contextPath}/issues/report" class="btn btn-primary">Report an ATM Issue</a>
                    </p>
                </div>
            </c:when>
            <c:otherwise>
                <div class="table-wrapper">
                    <table class="data-table">
                        <thead>
                            <tr>
                                <th>Reference #</th>
                                <th>ATM</th>
                                <th>Issue Type</th>
                                <th>Status</th>
                                <th>Submitted</th>
                                <th>Resolved</th>
                                <th>Action</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="issue" items="${issues}">
                                <tr class="${selectedIssue != null && selectedIssue.issueId == issue.issueId ? 'row-selected' : ''}">
                                    <td><span class="ref-code"><c:out value="${issue.referenceNumber}"/></span></td>
                                    <td>
                                        <strong><c:out value="${issue.atmCode}"/></strong><br>
                                        <span style="font-size: 0.82rem; color: var(--text-muted);"><c:out value="${issue.branchName}"/></span>
                                    </td>
                                    <td><c:out value="${issue.issueType.displayName}"/></td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${issue.status == 'OPEN'}">
                                                <span class="badge badge-open">Open</span>
                                            </c:when>
                                            <c:when test="${issue.status == 'IN_PROGRESS'}">
                                                <span class="badge badge-progress">In Progress</span>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="badge badge-resolved">Resolved</span>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td><c:out value="${issue.formattedCreatedAt}"/></td>
                                    <td><c:out value="${issue.formattedResolvedAt}"/></td>
                                    <td>
                                        <a href="${pageContext.request.contextPath}/issues/${issue.issueId}" class="btn btn-sm btn-outline-blue">
                                            View Details
                                        </a>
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
