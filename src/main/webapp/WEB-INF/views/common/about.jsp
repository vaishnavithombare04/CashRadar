<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>About | CashRadar</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/atm-search.css">
</head>
<body>
<header class="site-header">
    <div>
        <a href="${pageContext.request.contextPath}/" class="brand-link">CashRadar</a>
        <span class="brand-tagline">Smart ATM Cash Availability &amp; Locator</span>
    </div>
    <nav class="nav-links">
        <a href="${pageContext.request.contextPath}/">Find ATMs</a>
        <a href="${pageContext.request.contextPath}/about" class="active-link">About</a>
        <a href="${pageContext.request.contextPath}/contact">Contact</a>
        <sec:authorize access="hasRole('CUSTOMER')">
            <a href="${pageContext.request.contextPath}/issues/my">My Complaints</a>
        </sec:authorize>
        <sec:authorize access="hasAnyRole('OPS_ADMIN', 'SYS_ADMIN')">
            <a href="${pageContext.request.contextPath}/admin/dashboard">Admin Dashboard</a>
        </sec:authorize>
        <sec:authorize access="isAnonymous()">
            <a href="${pageContext.request.contextPath}/login">Sign In</a>
            <a href="${pageContext.request.contextPath}/register">Register</a>
        </sec:authorize>
        <sec:authorize access="isAuthenticated()">
            <span class="nav-user-pill"><sec:authentication property="name"/></span>
            <form method="post" action="${pageContext.request.contextPath}/logout" style="display:inline;">
                <sec:csrfInput/>
                <button type="submit" class="btn-nav-logout">Sign Out</button>
            </form>
        </sec:authorize>
    </nav>
</header>

<main class="page-container">
    <section class="search-hero" style="margin-bottom: 1.5rem;">
        <h1>About CashRadar</h1>
        <p class="search-subtitle">
            Smart ATM Cash Availability &amp; Locator System &mdash; Academic Prototype
        </p>

        <!-- Insert your About content manually below -->
        <div style="margin-top: 1.25rem; line-height: 1.7; color: var(--text-main);">
            <p>
                <strong>CashRadar</strong> helps customers locate nearby ATMs by city, area, or PIN code,
                check operational status, view administrator-updated denomination-wise cash availability estimates
                with freshness timestamps, and report ATM-related issues.
            </p>
            <p style="margin-top: 0.75rem;">
                <em>Edit this section in <code>src/main/webapp/WEB-INF/views/common/about.jsp</code> to add your team details, college/project information, and objectives.</em>
            </p>
        </div>
    </section>
</main>

<footer class="site-footer">
    CashRadar &mdash; Smart ATM Cash Availability &amp; Locator System
</footer>
</body>
</html>

