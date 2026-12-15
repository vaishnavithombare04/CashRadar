<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Report an ATM Issue | CashRadar</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/issues-reports.css">
</head>
<body>
<header class="topbar">
    <a class="topbar-brand" href="${pageContext.request.contextPath}/">CashRadar</a>
    <nav class="topbar-nav">
        <a href="${pageContext.request.contextPath}/">Find ATMs</a>
        <a href="${pageContext.request.contextPath}/issues/report" class="active-link">Report Issue</a>
        <a href="${pageContext.request.contextPath}/issues/my">My Complaints</a>
        <sec:authorize access="isAuthenticated()">
            <span class="nav-user-pill"><sec:authentication property="name"/></span>
            <form method="post" action="${pageContext.request.contextPath}/logout" style="display:inline;">
                <sec:csrfInput/>
                <button type="submit" class="btn-logout">Sign Out</button>
            </form>
        </sec:authorize>
    </nav>
</header>

<main class="page-container" style="max-width: 820px;">
    <div class="page-header">
        <div>
            <h1>Report an ATM Issue</h1>
            <p class="page-subtitle">Submit a complaint for an active ATM and receive a unique tracking reference.</p>
        </div>
        <a href="${pageContext.request.contextPath}/issues/my" class="btn btn-secondary">View My Complaints</a>
    </div>

    <section class="card">
        <form:form method="post"
                   action="${pageContext.request.contextPath}/issues/report"
                   modelAttribute="issueForm">

            <div class="form-group">
                <label for="atmId">Select ATM Location</label>
                <form:select path="atmId" id="atmId" cssClass="form-control">
                    <form:option value="">-- Choose an Active ATM --</form:option>
                    <c:forEach var="atm" items="${activeAtms}">
                        <form:option value="${atm.atmId}">
                            ${atm.atmCode} — ${atm.branchName} (${atm.area}, ${atm.city})
                        </form:option>
                    </c:forEach>
                </form:select>
                <form:errors path="atmId" cssClass="field-error"/>
            </div>

            <div class="form-group">
                <label for="issueType">Issue Type</label>
                <form:select path="issueType" id="issueType" cssClass="form-control">
                    <form:option value="">-- Select Issue Category --</form:option>
                    <c:forEach var="type" items="${issueTypes}">
                        <form:option value="${type}">${type.displayName}</form:option>
                    </c:forEach>
                </form:select>
                <form:errors path="issueType" cssClass="field-error"/>
            </div>

            <div class="form-group">
                <label for="description">Issue Description</label>
                <form:textarea path="description" id="description" cssClass="form-control"
                               placeholder="Describe what happened (minimum 10 characters), e.g., ATM screen shows out of cash after card insertion."/>
                <form:errors path="description" cssClass="field-error"/>
            </div>

            <div class="form-actions">
                <button type="submit" class="btn btn-primary">Submit Complaint</button>
                <a href="${pageContext.request.contextPath}/" class="btn btn-secondary">Cancel</a>
            </div>
        </form:form>
    </section>
</main>

<footer class="site-footer">
    CashRadar &mdash; Smart ATM Cash Availability &amp; Locator System
</footer>
</body>
</html>
