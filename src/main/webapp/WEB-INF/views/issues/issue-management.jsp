<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>ATM Issue Queue | CashRadar Admin</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/issues-reports.css">
</head>
<body>
<header class="topbar">
    <a class="topbar-brand" href="${pageContext.request.contextPath}/">CashRadar Admin</a>
    <nav class="topbar-nav">
        <a href="${pageContext.request.contextPath}/">Home</a>
        <a href="${pageContext.request.contextPath}/admin/atms">ATM Directory</a>
        <a href="${pageContext.request.contextPath}/admin/issues" class="active-link">Issue Queue</a>
        <a href="${pageContext.request.contextPath}/admin/reports/atms">Reports</a>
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
            <h1>ATM Issue &amp; Complaint Management</h1>
            <p class="page-subtitle">Review customer complaints, update lifecycle status, and record resolution notes.</p>
        </div>
        <a href="${pageContext.request.contextPath}/admin/reports/issues" class="btn btn-outline-blue">
            View Complaint Reports
        </a>
    </div>

    <c:if test="${not empty successMessage}">
        <div class="alert alert-success"><c:out value="${successMessage}"/></div>
    </c:if>

    <c:if test="${not empty errorMessage}">
        <div class="alert alert-error"><c:out value="${errorMessage}"/></div>
    </c:if>

    <section class="card">
        <form method="get" action="${pageContext.request.contextPath}/admin/issues" class="form-grid-3">
            <div class="form-group" style="margin-bottom: 0;">
                <label for="status">Filter by Status</label>
                <select id="status" name="status" class="form-control">
                    <option value="">All Statuses</option>
                    <c:forEach var="st" items="${statuses}">
                        <option value="${st.name()}" ${selectedStatus == st ? 'selected' : ''}>
                            <c:out value="${st.displayName}"/>
                        </option>
                    </c:forEach>
                </select>
            </div>

            <div class="form-group" style="margin-bottom: 0;">
                <label for="issueType">Filter by Issue Type</label>
                <select id="issueType" name="issueType" class="form-control">
                    <option value="">All Issue Types</option>
                    <c:forEach var="tp" items="${issueTypes}">
                        <option value="${tp.name()}" ${selectedType == tp ? 'selected' : ''}>
                            <c:out value="${tp.displayName}"/>
                        </option>
                    </c:forEach>
                </select>
            </div>

            <div class="form-actions" style="margin-top: 0;">
                <button type="submit" class="btn btn-primary">Filter Queue</button>
                <a href="${pageContext.request.contextPath}/admin/issues" class="btn btn-secondary">Reset</a>
            </div>
        </form>
    </section>

    <c:if test="${not empty selectedIssue}">
        <section class="card">
            <h2 class="card-title">
                Inspect &amp; Update Complaint: <span class="ref-code"><c:out value="${selectedIssue.referenceNumber}"/></span>
            </h2>

            <div class="two-col-grid">
                <div>
                    <div class="detail-meta-grid">
                        <div>
                            <div class="meta-label">ATM</div>
                            <div class="meta-value">
                                <strong><c:out value="${selectedIssue.atmCode}"/></strong> &mdash; <c:out value="${selectedIssue.branchName}"/>
                            </div>
                        </div>
                        <div>
                            <div class="meta-label">Customer</div>
                            <div class="meta-value">
                                <c:out value="${selectedIssue.customerName}"/> (<c:out value="${selectedIssue.customerEmail}"/>)
                            </div>
                        </div>
                        <div>
                            <div class="meta-label">Issue Type</div>
                            <div class="meta-value"><c:out value="${selectedIssue.issueType.displayName}"/></div>
                        </div>
                        <div>
                            <div class="meta-label">Current Status</div>
                            <div class="meta-value">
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
                        <div>
                            <div class="meta-label">Submitted At</div>
                            <div class="meta-value"><c:out value="${selectedIssue.formattedCreatedAt}"/></div>
                        </div>
                        <div>
                            <div class="meta-label">Resolved At</div>
                            <div class="meta-value"><c:out value="${selectedIssue.formattedResolvedAt}"/></div>
                        </div>
                    </div>

                    <div style="margin-bottom: 1rem;">
                        <div class="meta-label">Customer Description</div>
                        <div class="meta-value"><c:out value="${selectedIssue.description}"/></div>
                    </div>

                    <c:if test="${not empty selectedIssue.history}">
                        <div class="meta-label" style="margin-bottom: 0.45rem;">Audit / Transition History</div>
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
                </div>

                <div>
                    <form:form method="post"
                               action="${pageContext.request.contextPath}/admin/issues/${selectedIssue.issueId}/status"
                               modelAttribute="statusUpdateForm">
                        <div class="form-group">
                            <label for="updateStatus">Update Status</label>
                            <form:select path="status" id="updateStatus" cssClass="form-control">
                                <c:forEach var="st" items="${statuses}">
                                    <form:option value="${st}">${st.displayName}</form:option>
                                </c:forEach>
                            </form:select>
                            <form:errors path="status" cssClass="field-error"/>
                        </div>

                        <div class="form-group">
                            <label for="resolutionNotes">Resolution / Investigation Notes</label>
                            <form:textarea path="resolutionNotes" id="resolutionNotes" cssClass="form-control"
                                           placeholder="Enter action taken or resolution details (required when marking Resolved)"/>
                            <form:errors path="resolutionNotes" cssClass="field-error"/>
                        </div>

                        <div class="form-actions">
                            <button type="submit" class="btn btn-primary">Save Status Update</button>
                            <a href="${pageContext.request.contextPath}/admin/issues" class="btn btn-secondary">Close Panel</a>
                        </div>
                    </form:form>
                </div>
            </div>
        </section>
    </c:if>

    <section class="card">
        <h2 class="card-title">Issue Queue (<c:out value="${issues.size()}"/>)</h2>
        <c:choose>
            <c:when test="${empty issues}">
                <div class="empty-state">
                    <p>No complaints found matching the selected filters.</p>
                </div>
            </c:when>
            <c:otherwise>
                <div class="table-wrapper">
                    <table class="data-table">
                        <thead>
                            <tr>
                                <th>Reference #</th>
                                <th>Customer</th>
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
                                        <c:out value="${issue.customerName}"/><br>
                                        <span style="font-size: 0.8rem; color: var(--text-muted);"><c:out value="${issue.customerEmail}"/></span>
                                    </td>
                                    <td>
                                        <strong><c:out value="${issue.atmCode}"/></strong><br>
                                        <span style="font-size: 0.8rem; color: var(--text-muted);"><c:out value="${issue.branchName}"/></span>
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
                                        <c:url var="manageUrl" value="/admin/issues">
                                            <c:param name="selectedId" value="${issue.issueId}"/>
                                            <c:if test="${selectedStatus != null}"><c:param name="status" value="${selectedStatus.name()}"/></c:if>
                                            <c:if test="${selectedType != null}"><c:param name="issueType" value="${selectedType.name()}"/></c:if>
                                        </c:url>
                                        <a href="${manageUrl}" class="btn btn-sm btn-outline-blue">Manage</a>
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
