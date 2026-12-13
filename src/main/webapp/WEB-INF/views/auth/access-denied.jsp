<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Access Denied | Smart ATM System</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/auth.css">
</head>
<body>
<header class="auth-header">
    <a href="${pageContext.request.contextPath}/">Smart ATM Locator</a>
    <nav class="nav-links">
        <a href="${pageContext.request.contextPath}/">Home</a>
    </nav>
</header>

<main class="auth-container">
    <section class="auth-card">
        <h1>403 — Access Denied</h1>
        <p class="auth-subtitle">You do not have permission to view this page.</p>

        <div class="alert alert-error">
            Your current role does not authorize access to the requested resource.
        </div>

        <div style="display: flex; gap: 0.75rem; flex-wrap: wrap;">
            <a href="${pageContext.request.contextPath}/" class="btn-secondary">Return Home</a>
            <sec:authorize access="isAnonymous()">
                <a href="${pageContext.request.contextPath}/login" class="btn-secondary">Sign In</a>
            </sec:authorize>
            <sec:authorize access="isAuthenticated()">
                <form method="post" action="${pageContext.request.contextPath}/logout" style="display:inline;">
                    <sec:csrfInput/>
                    <button type="submit" class="btn-secondary" style="border:none; cursor:pointer;">Sign Out</button>
                </form>
            </sec:authorize>
        </div>
    </section>
</main>
</body>
</html>

