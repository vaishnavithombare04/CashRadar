<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>User Management | CashRadar System Admin</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>

<div class="app-shell">
    <jsp:include page="/WEB-INF/views/common/sidebar.jsp">
        <jsp:param name="activePage" value="users"/>
    </jsp:include>

    <main class="main-content">
        <div class="page-header">
            <div>
                <h1>User &amp; Role Management</h1>
                <p class="page-subtitle">View registered accounts, assign roles, and enforce administrative safeguards.</p>
            </div>
            <a href="${pageContext.request.contextPath}/sysadmin/audit-logs" class="btn btn-secondary btn-sm">View Audit Logs</a>
        </div>

        <jsp:include page="/WEB-INF/views/common/alerts.jsp"/>

        <section class="card">
            <div class="card-header-row">
                <h2 class="card-title">Registered Accounts (<c:out value="${users.size()}"/>)</h2>
                <span class="subtext">Self-demotion and deactivating the last active System Administrator are blocked.</span>
            </div>

            <c:choose>
                <c:when test="${empty users}">
                    <div class="empty-state">No registered users found.</div>
                </c:when>
                <c:otherwise>
                    <div class="table-wrapper">
                        <table class="data-table">
                            <thead>
                                <tr>
                                    <th>User ID</th>
                                    <th>Full Name</th>
                                    <th>Email</th>
                                    <th>Current Role</th>
                                    <th>Account Status</th>
                                    <th>Created Date</th>
                                    <th>Assign Role</th>
                                    <th>Status Action</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="u" items="${users}">
                                    <tr class="${u.active ? '' : 'row-inactive'}">
                                        <td>#<c:out value="${u.userId}"/></td>
                                        <td>
                                            <strong><c:out value="${u.fullName}"/></strong>
                                            <c:if test="${currentAdminId != null && currentAdminId == u.userId}">
                                                <span class="badge badge-info">You</span>
                                            </c:if>
                                        </td>
                                        <td><c:out value="${u.email}"/></td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${u.role == 'ROLE_SYS_ADMIN'}">
                                                    <span class="badge badge-danger"><c:out value="${u.role.displayName}"/></span>
                                                </c:when>
                                                <c:when test="${u.role == 'ROLE_OPS_ADMIN'}">
                                                    <span class="badge badge-warning"><c:out value="${u.role.displayName}"/></span>
                                                </c:when>
                                                <c:otherwise>
                                                    <span class="badge badge-info"><c:out value="${u.role.displayName}"/></span>
                                                </c:otherwise>
                                            </c:choose>
                                        </td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${u.active}">
                                                    <span class="badge badge-success">Active</span>
                                                </c:when>
                                                <c:otherwise>
                                                    <span class="badge badge-neutral">Disabled</span>
                                                </c:otherwise>
                                            </c:choose>
                                        </td>
                                        <td style="white-space: nowrap;"><c:out value="${u.formattedCreatedAt}"/></td>
                                        <td>
                                            <form method="post"
                                                  action="${pageContext.request.contextPath}/sysadmin/users/${u.userId}/role"
                                                  class="inline-form">
                                                <sec:csrfInput/>
                                                <select name="role" class="role-select" aria-label="Select role for ${u.email}">
                                                    <c:forEach var="r" items="${roles}">
                                                        <option value="${r.name()}" ${r == u.role ? 'selected' : ''}>
                                                            <c:out value="${r.name()}"/> (<c:out value="${r.displayName}"/>)
                                                        </option>
                                                    </c:forEach>
                                                </select>
                                                <button type="submit" class="btn btn-primary btn-sm">Update Role</button>
                                            </form>
                                        </td>
                                        <td>
                                            <form method="post"
                                                  action="${pageContext.request.contextPath}/sysadmin/users/${u.userId}/toggle"
                                                  class="inline-form">
                                                <sec:csrfInput/>
                                                <c:choose>
                                                    <c:when test="${u.active}">
                                                        <button type="submit" class="btn btn-danger-outline btn-sm">
                                                            Disable
                                                        </button>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <button type="submit" class="btn btn-success-outline btn-sm">
                                                            Enable
                                                        </button>
                                                    </c:otherwise>
                                                </c:choose>
                                            </form>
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
</div>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
</body>
</html>
