<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Sign In | CashRadar</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/auth.css">
</head>
<body>
<header class="auth-header">
    <a href="${pageContext.request.contextPath}/">CashRadar</a>
    <nav class="nav-links">
        <a href="${pageContext.request.contextPath}/">Home</a>
        <a href="${pageContext.request.contextPath}/about">About</a>
        <a href="${pageContext.request.contextPath}/contact">Contact</a>
        <a href="${pageContext.request.contextPath}/register">Register</a>
    </nav>
</header>

<main class="auth-container">
    <section class="auth-card">
        <h1>Sign In</h1>
        <p class="auth-subtitle">Access your customer or administrator account</p>

        <c:if test="${param.error != null}">
            <div class="alert alert-error">
                Invalid email or password. Please check your credentials and try again.
            </div>
        </c:if>

        <c:if test="${param.logout != null}">
            <div class="alert alert-success">
                You have been signed out successfully.
            </div>
        </c:if>

        <c:if test="${param.registered != null}">
            <div class="alert alert-success">
                Registration successful. Please sign in with your email and password.
            </div>
        </c:if>

        <form method="post" action="${pageContext.request.contextPath}/login">
            <sec:csrfInput/>

            <div class="form-group">
                <label for="email">Email Address</label>
                <input id="email" name="email" type="email" class="form-control"
                       placeholder="you@example.com" required autofocus>
            </div>

            <div class="form-group">
                <label for="password">Password</label>
                <input id="password" name="password" type="password" class="form-control"
                       placeholder="Enter your password" required>
            </div>

            <button type="submit" class="btn-primary">Sign In</button>
        </form>

        <div class="auth-footer-links">
            New customer? <a href="${pageContext.request.contextPath}/register">Create an account</a>
        </div>
    </section>
</main>
</body>
</html>

