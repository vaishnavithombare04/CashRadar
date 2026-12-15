<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<aside class="sidebar" aria-label="Admin Navigation">
    <sec:authorize access="hasAnyRole('OPS_ADMIN', 'SYS_ADMIN')">
        <div class="sidebar-section-label">Operations</div>
        <ul class="sidebar-menu">
            <li>
                <a href="${pageContext.request.contextPath}/admin/dashboard"
                   class="sidebar-link ${param.activePage == 'dashboard' ? 'active' : ''}">
                    Admin Dashboard
                </a>
            </li>
            <li>
                <a href="${pageContext.request.contextPath}/admin/atms"
                   class="sidebar-link ${param.activePage == 'atms' ? 'active' : ''}">
                    ATM Directory
                </a>
            </li>
            <li>
                <a href="${pageContext.request.contextPath}/admin/issues"
                   class="sidebar-link ${param.activePage == 'issues' ? 'active' : ''}">
                    Issue Queue
                </a>
            </li>
            <li>
                <a href="${pageContext.request.contextPath}/admin/reports/atms"
                   class="sidebar-link ${param.activePage == 'reports' ? 'active' : ''}">
                    ATM Reports
                </a>
            </li>
            <li>
                <a href="${pageContext.request.contextPath}/admin/reports/cash"
                   class="sidebar-link">
                    Cash Reports
                </a>
            </li>
            <li>
                <a href="${pageContext.request.contextPath}/admin/reports/issues"
                   class="sidebar-link">
                    Complaint &amp; Audit Reports
                </a>
            </li>
        </ul>
    </sec:authorize>

    <sec:authorize access="hasRole('SYS_ADMIN')">
        <div class="sidebar-section-label">System Admin</div>
        <ul class="sidebar-menu">
            <li>
                <a href="${pageContext.request.contextPath}/sysadmin/users"
                   class="sidebar-link ${param.activePage == 'users' ? 'active' : ''}">
                    User Management
                </a>
            </li>
            <li>
                <a href="${pageContext.request.contextPath}/sysadmin/audit-logs"
                   class="sidebar-link ${param.activePage == 'audit' ? 'active' : ''}">
                    Audit Logs
                </a>
            </li>
        </ul>
    </sec:authorize>
</aside>
