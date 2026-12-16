<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Contact Us | CashRadar</title>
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
        <a href="${pageContext.request.contextPath}/about">About</a>
        <a href="${pageContext.request.contextPath}/contact" class="active-link">Contact</a>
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
        <h1>Contact CashRadar</h1>
        <p class="search-subtitle">
            Support, project inquiries, and team contact details
        </p>

        <!-- Insert your Contact details manually below -->
        <div style="margin-top: 1.25rem; line-height: 1.8; color: var(--text-main);">
            <p><strong>Support Email:</strong> support@cashradar.local</p>
            <p><strong>Helpline:</strong> +91-00000-00000</p>
            <p><strong>Office / Campus Address:</strong> Update your address here</p>
            <p style="margin-top: 0.75rem;">
                <em>Edit this section in <code>src/main/webapp/WEB-INF/views/common/contact.jsp</code> to insert your actual contact details.</em>
            </p>
        </div>
    </section>
</main>

<footer class="site-footer">
    CashRadar &mdash; Smart ATM Cash Availability &amp; Locator System
</footer>
</body>
</html>

