<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<nav class="topbar-nav" aria-label="Main Navigation">
    <a href="${pageContext.request.contextPath}/">Find ATMs</a>
    <a href="${pageContext.request.contextPath}/about">About</a>
    <a href="${pageContext.request.contextPath}/contact">Contact</a>
    <sec:authorize access="hasRole('CUSTOMER')">
        <a href="${pageContext.request.contextPath}/issues/my">My Complaints</a>
    </sec:authorize>
    <sec:authorize access="hasAnyRole('OPS_ADMIN', 'SYS_ADMIN')">
        <a href="${pageContext.request.contextPath}/admin/dashboard">Dashboard</a>
        <a href="${pageContext.request.contextPath}/admin/atms">ATMs</a>
        <a href="${pageContext.request.contextPath}/admin/issues">Issues</a>
        <a href="${pageContext.request.contextPath}/admin/reports/atms">Reports</a>
    </sec:authorize>
    <sec:authorize access="hasRole('SYS_ADMIN')">
        <a href="${pageContext.request.contextPath}/sysadmin/users">Users</a>
        <a href="${pageContext.request.contextPath}/sysadmin/audit-logs">Audit Logs</a>
    </sec:authorize>
    <sec:authorize access="isAnonymous()">
        <a href="${pageContext.request.contextPath}/login">Sign In</a>
        <a href="${pageContext.request.contextPath}/register">Register</a>
    </sec:authorize>
</nav>
