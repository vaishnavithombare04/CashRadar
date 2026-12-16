<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Find ATMs &amp; Cash Availability | CashRadar</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/atm-search.css">
</head>
<body>
<header class="site-header">
    <div>
        <a href="${pageContext.request.contextPath}/" class="brand-link">CashRadar</a>
        <span class="brand-tagline">Smart ATM Cash Availability &amp; Locator</span>
    </div>
    <nav class="nav-links">
        <a href="${pageContext.request.contextPath}/" class="active-link">Find ATMs</a>
        <a href="${pageContext.request.contextPath}/about">About</a>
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
    <section class="search-hero">
        <h1>Locate Nearby ATMs &amp; Check Estimated Cash</h1>
        <p class="search-subtitle">
            Search active ATMs by city, area, or PIN code and filter by operational status or supported services.
        </p>

        <form:form method="get"
                   action="${pageContext.request.contextPath}/atms/search"
                   modelAttribute="criteria">
            <div class="filter-grid">
                <div class="form-group">
                    <label for="city">City</label>
                    <form:input path="city" id="city" cssClass="form-control" placeholder="e.g., Pune, Mumbai"/>
                    <form:errors path="city" cssClass="field-error"/>
                </div>

                <div class="form-group">
                    <label for="area">Area / Locality</label>
                    <form:input path="area" id="area" cssClass="form-control" placeholder="e.g., Kothrud, Shivajinagar"/>
                    <form:errors path="area" cssClass="field-error"/>
                </div>

                <div class="form-group">
                    <label for="pinCode">PIN Code</label>
                    <form:input path="pinCode" id="pinCode" cssClass="form-control" placeholder="e.g., 411038"/>
                    <form:errors path="pinCode" cssClass="field-error"/>
                </div>

                <div class="form-group">
                    <label for="operationalStatus">Operational Status</label>
                    <form:select path="operationalStatus" id="operationalStatus" cssClass="form-control">
                        <form:option value="">All Statuses (Active ATMs)</form:option>
                        <c:forEach var="st" items="${statuses}">
                            <form:option value="${st}">${st.displayName}</form:option>
                        </c:forEach>
                    </form:select>
                </div>
            </div>

            <c:if test="${not empty services}">
                <div class="services-filter-box">
                    <span class="services-filter-label">Supported Services</span>
                    <div class="services-checkbox-grid">
                        <c:forEach var="svc" items="${services}">
                            <label class="service-checkbox-item">
                                <form:checkbox path="serviceIds" value="${svc.serviceId}"/>
                                <span><c:out value="${svc.serviceName}"/></span>
                            </label>
                        </c:forEach>
                    </div>
                </div>
            </c:if>

            <div class="form-actions">
                <button type="submit" class="btn-primary">Search ATMs</button>
                <a href="${pageContext.request.contextPath}/atms/search" class="btn-secondary">Browse All Active ATMs</a>
            </div>
        </form:form>
    </section>

    <section>
        <div class="section-header">
            <h2>Recently Updated Active ATMs</h2>
            <span class="result-count-text">Showing active ATMs with latest reported estimates</span>
        </div>

        <c:choose>
            <c:when test="${empty recentAtms}">
                <div class="empty-state-card">
                    <h3>No Active ATMs Available Yet</h3>
                    <p>ATM records will appear here once added by an Operations Administrator.</p>
                </div>
            </c:when>
            <c:otherwise>
                <div class="atm-grid">
                    <c:forEach var="atm" items="${recentAtms}">
                        <article class="atm-card">
                            <div>
                                <div class="atm-card-top">
                                    <div>
                                        <span class="atm-code-tag"><c:out value="${atm.atmCode}"/></span>
                                        <h3 class="atm-branch-title"><c:out value="${atm.branchName}"/></h3>
                                    </div>
                                    <c:choose>
                                        <c:when test="${atm.operationalStatus == 'ACTIVE'}">
                                            <span class="badge badge-success">Active</span>
                                        </c:when>
                                        <c:when test="${atm.operationalStatus == 'OUT_OF_SERVICE'}">
                                            <span class="badge badge-error">Out of Service</span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="badge badge-warning">Temporarily Closed</span>
                                        </c:otherwise>
                                    </c:choose>
                                </div>

                                <p class="atm-address">
                                    <c:out value="${atm.addressLine}"/>, <c:out value="${atm.area}"/>,
                                    <c:out value="${atm.city}"/> - <c:out value="${atm.pinCode}"/>
                                </p>
                            </div>

                            <div class="cash-summary-box">
                                <div class="cash-label">Estimated Cash</div>
                                <div class="cash-amount-row">
                                    <c:choose>
                                        <c:when test="${atm.estimatedCash != null}">
                                            <span class="cash-amount">
                                                &#8377;<fmt:formatNumber value="${atm.estimatedCash}" type="number" maxFractionDigits="0"/>
                                            </span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="cash-unavailable">Not Available</span>
                                        </c:otherwise>
                                    </c:choose>

                                    <c:choose>
                                        <c:when test="${atm.freshnessStatus == 'RECENTLY_UPDATED'}">
                                            <span class="badge badge-success"><c:out value="${atm.freshnessStatus.displayLabel}"/></span>
                                        </c:when>
                                        <c:when test="${atm.freshnessStatus == 'OUTDATED'}">
                                            <span class="badge badge-warning"><c:out value="${atm.freshnessStatus.displayLabel}"/></span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="badge badge-neutral">No Update Recorded</span>
                                        </c:otherwise>
                                    </c:choose>
                                </div>
                                <div class="cash-updated-time">
                                    Last Updated: <c:out value="${atm.formattedLastUpdated}"/>
                                </div>
                            </div>

                            <c:if test="${not empty atm.supportedServices}">
                                <div class="service-pills">
                                    <c:forEach var="svcName" items="${atm.supportedServices}">
                                        <span class="service-pill"><c:out value="${svcName}"/></span>
                                    </c:forEach>
                                </div>
                            </c:if>

                            <div class="atm-card-footer">
                                <a href="${pageContext.request.contextPath}/atms/${atm.atmId}" class="btn-outline-blue">
                                    View Details
                                </a>
                            </div>
                        </article>
                    </c:forEach>
                </div>
            </c:otherwise>
        </c:choose>
    </section>
</main>

<footer class="site-footer">
    CashRadar &mdash; Smart ATM Cash Availability &amp; Locator System
</footer>
</body>
</html>
