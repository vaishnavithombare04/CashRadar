<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Customer Registration | CashRadar</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/auth.css">
</head>
<body>
<header class="auth-header">
    <a href="${pageContext.request.contextPath}/">CashRadar</a>
    <nav class="nav-links">
        <a href="${pageContext.request.contextPath}/">Home</a>
        <a href="${pageContext.request.contextPath}/about">About</a>
        <a href="${pageContext.request.contextPath}/contact">Contact</a>
        <a href="${pageContext.request.contextPath}/login">Sign In</a>
    </nav>
</header>

<main class="auth-container">
    <section class="auth-card">
        <h1>Customer Registration</h1>
        <p class="auth-subtitle">Create an account to report and track ATM issues</p>

        <form:form method="post"
                   action="${pageContext.request.contextPath}/register"
                   modelAttribute="registerDto">

            <div class="form-group">
                <label for="fullName">Full Name</label>
                <form:input path="fullName" id="fullName" cssClass="form-control" placeholder="Enter your full name"/>
                <form:errors path="fullName" cssClass="field-error"/>
            </div>

            <div class="form-group">
                <label for="email">Email Address</label>
                <form:input path="email" id="email" type="email" cssClass="form-control" placeholder="you@example.com"/>
                <form:errors path="email" cssClass="field-error"/>
            </div>

            <div class="form-group">
                <label for="password">Password</label>
                <form:password path="password" id="password" cssClass="form-control" placeholder="Minimum 6 characters"/>
                <form:errors path="password" cssClass="field-error"/>
            </div>

            <div class="form-group">
                <label for="confirmPassword">Confirm Password</label>
                <form:password path="confirmPassword" id="confirmPassword" cssClass="form-control" placeholder="Re-enter password"/>
                <form:errors path="confirmPassword" cssClass="field-error"/>
            </div>

            <button type="submit" class="btn-primary">Create Account</button>
        </form:form>

        <div class="auth-footer-links">
            Already registered? <a href="${pageContext.request.contextPath}/login">Sign in here</a>
        </div>
    </section>
</main>
</body>
</html>

