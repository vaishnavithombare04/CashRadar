<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>System Audit Logs | CashRadar</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/audit.css">
</head>
<body>
<header class="topbar">
    <a class="topbar-brand" href="${pageContext.request.contextPath}/">CashRadar System Admin</a>
    <nav class="topbar-nav">
        <a href="${pageContext.request.contextPath}/">Home</a>
        <a href="${pageContext.request.contextPath}/admin/atms">ATM Directory</a>
        <a href="${pageContext.request.contextPath}/sysadmin/audit-logs">Audit Logs</a>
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
            <h1>Administrative &amp; Operational Audit Logs</h1>
            <p class="page-subtitle">Immutable trail of ATM changes, operational status transitions, cash updates, and system events.</p>
        </div>
    </div>

    <c:if test="${not empty errorMessage}">
        <div class="alert-error"><c:out value="${errorMessage}"/></div>
    </c:if>

    <section class="card">
        <form method="get" action="${pageContext.request.contextPath}/sysadmin/audit-logs" class="filter-grid">
            <div class="form-group">
                <label for="entityType">Entity Type</label>
                <select id="entityType" name="entityType" class="form-control">
                    <option value="">All Entities</option>
                    <c:forEach var="et" items="${entityTypes}">
                        <option value="${et}" ${filter.entityType == et ? 'selected' : ''}>
                            <c:out value="${et}"/>
                        </option>
                    </c:forEach>
                </select>
            </div>

            <div class="form-group">
                <label for="action">Action</label>
                <select id="action" name="action" class="form-control">
                    <option value="">All Actions</option>
                    <c:forEach var="act" items="${actions}">
                        <option value="${act}" ${filter.action == act ? 'selected' : ''}>
                            <c:out value="${act}"/>
                        </option>
                    </c:forEach>
                </select>
            </div>

            <div class="form-group">
                <label for="actorUserId">Actor (User)</label>
                <select id="actorUserId" name="actorUserId" class="form-control">
                    <option value="">All Users</option>
                    <c:forEach var="u" items="${actors}">
                        <option value="${u.userId}" ${filter.actorUserId == u.userId ? 'selected' : ''}>
                            <c:out value="${u.fullName}"/> (<c:out value="${u.email}"/>)
                        </option>
                    </c:forEach>
                </select>
            </div>

            <div class="form-group">
                <label for="actorKeyword">Actor Search</label>
                <input id="actorKeyword" name="actorKeyword" type="text" class="form-control"
                       value="<c:out value='${filter.actorKeyword}'/>"
                       placeholder="Name, email, or SYSTEM">
            </div>

            <div class="form-group">
                <label for="fromDate">From Date</label>
                <input id="fromDate" name="fromDate" type="date" class="form-control"
                       value="<c:out value='${filter.fromDate}'/>">
            </div>

            <div class="form-group">
                <label for="toDate">To Date</label>
                <input id="toDate" name="toDate" type="date" class="form-control"
                       value="<c:out value='${filter.toDate}'/>">
            </div>

            <div class="filter-actions">
                <button type="submit" class="btn btn-primary">Filter Logs</button>
                <a href="${pageContext.request.contextPath}/sysadmin/audit-logs" class="btn btn-secondary">Reset</a>
            </div>
        </form>
    </section>

    <section class="card">
        <div class="meta-bar">
            <span>
                Total Matching Records: <strong><c:out value="${auditPage.totalElements}"/></strong>
            </span>
            <c:if test="${auditPage.totalPages > 0}">
                <span>
                    Page <strong><c:out value="${auditPage.number + 1}"/></strong> of
                    <strong><c:out value="${auditPage.totalPages}"/></strong>
                </span>
            </c:if>
        </div>

        <c:choose>
            <c:when test="${auditPage.numberOfElements == 0}">
                <div class="empty-state">
                    <p>No audit log entries match the selected filters.</p>
                </div>
            </c:when>
            <c:otherwise>
                <div class="table-wrapper">
                    <table class="data-table">
                        <thead>
                            <tr>
                                <th>ID</th>
                                <th>Timestamp</th>
                                <th>Actor</th>
                                <th>Action</th>
                                <th>Entity</th>
                                <th>Details (Old / New Values)</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="entry" items="${auditPage.content}">
                                <tr>
                                    <td>#<c:out value="${entry.auditId}"/></td>
                                    <td style="white-space: nowrap;"><c:out value="${entry.formattedCreatedAt}"/></td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${entry.systemGenerated}">
                                                <span class="badge badge-muted">System</span>
                                                <span class="subtext"><c:out value="${entry.actorName}"/></span>
                                            </c:when>
                                            <c:otherwise>
                                                <strong><c:out value="${entry.actorName}"/></strong>
                                                <span class="subtext">
                                                    <c:out value="${entry.actorEmail}"/>
                                                    <c:if test="${not empty entry.actorRole}">
                                                        &middot; <c:out value="${entry.actorRole}"/>
                                                    </c:if>
                                                </span>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${entry.action == 'CREATE_ATM' || entry.action == 'ACTIVATE_ATM'}">
                                                <span class="badge badge-success"><c:out value="${entry.action}"/></span>
                                            </c:when>
                                            <c:when test="${entry.action == 'DEACTIVATE_ATM'}">
                                                <span class="badge badge-danger"><c:out value="${entry.action}"/></span>
                                            </c:when>
                                            <c:when test="${entry.action == 'ATM_STATUS_CHANGE'}">
                                                <span class="badge badge-warning"><c:out value="${entry.action}"/></span>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="badge badge-info"><c:out value="${entry.action}"/></span>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td>
                                        <strong><c:out value="${entry.entityType}"/></strong>
                                        <c:if test="${entry.entityId != null}">
                                            <span class="subtext">ID #<c:out value="${entry.entityId}"/></span>
                                        </c:if>
                                    </td>
                                    <td class="details-cell"><c:out value="${entry.details}"/></td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>

                <c:if test="${auditPage.totalPages > 1}">
                    <div class="pagination">
                        <span class="page-subtitle">
                            Showing <c:out value="${auditPage.numberOfElements}"/> records on this page
                        </span>
                        <div class="pagination-links">
                            <c:url var="prevUrl" value="/sysadmin/audit-logs">
                                <c:param name="page" value="${auditPage.number - 1}"/>
                                <c:param name="size" value="${filter.size}"/>
                                <c:if test="${not empty filter.entityType}"><c:param name="entityType" value="${filter.entityType}"/></c:if>
                                <c:if test="${not empty filter.action}"><c:param name="action" value="${filter.action}"/></c:if>
                                <c:if test="${filter.actorUserId != null}"><c:param name="actorUserId" value="${filter.actorUserId}"/></c:if>
                                <c:if test="${not empty filter.actorKeyword}"><c:param name="actorKeyword" value="${filter.actorKeyword}"/></c:if>
                                <c:if test="${filter.fromDate != null}"><c:param name="fromDate" value="${filter.fromDate}"/></c:if>
                                <c:if test="${filter.toDate != null}"><c:param name="toDate" value="${filter.toDate}"/></c:if>
                            </c:url>

                            <a href="${prevUrl}" class="page-link ${auditPage.first ? 'disabled' : ''}">Previous</a>

                            <c:forEach begin="0" end="${auditPage.totalPages - 1}" var="p">
                                <c:url var="pageUrl" value="/sysadmin/audit-logs">
                                    <c:param name="page" value="${p}"/>
                                    <c:param name="size" value="${filter.size}"/>
                                    <c:if test="${not empty filter.entityType}"><c:param name="entityType" value="${filter.entityType}"/></c:if>
                                    <c:if test="${not empty filter.action}"><c:param name="action" value="${filter.action}"/></c:if>
                                    <c:if test="${filter.actorUserId != null}"><c:param name="actorUserId" value="${filter.actorUserId}"/></c:if>
                                    <c:if test="${not empty filter.actorKeyword}"><c:param name="actorKeyword" value="${filter.actorKeyword}"/></c:if>
                                    <c:if test="${filter.fromDate != null}"><c:param name="fromDate" value="${filter.fromDate}"/></c:if>
                                    <c:if test="${filter.toDate != null}"><c:param name="toDate" value="${filter.toDate}"/></c:if>
                                </c:url>
                                <a href="${pageUrl}" class="page-link ${p == auditPage.number ? 'active' : ''}">${p + 1}</a>
                            </c:forEach>

                            <c:url var="nextUrl" value="/sysadmin/audit-logs">
                                <c:param name="page" value="${auditPage.number + 1}"/>
                                <c:param name="size" value="${filter.size}"/>
                                <c:if test="${not empty filter.entityType}"><c:param name="entityType" value="${filter.entityType}"/></c:if>
                                <c:if test="${not empty filter.action}"><c:param name="action" value="${filter.action}"/></c:if>
                                <c:if test="${filter.actorUserId != null}"><c:param name="actorUserId" value="${filter.actorUserId}"/></c:if>
                                <c:if test="${not empty filter.actorKeyword}"><c:param name="actorKeyword" value="${filter.actorKeyword}"/></c:if>
                                <c:if test="${filter.fromDate != null}"><c:param name="fromDate" value="${filter.fromDate}"/></c:if>
                                <c:if test="${filter.toDate != null}"><c:param name="toDate" value="${filter.toDate}"/></c:if>
                            </c:url>

                            <a href="${nextUrl}" class="page-link ${auditPage.last ? 'disabled' : ''}">Next</a>
                        </div>
                    </div>
                </c:if>
            </c:otherwise>
        </c:choose>
    </section>
</main>
</body>
</html>
