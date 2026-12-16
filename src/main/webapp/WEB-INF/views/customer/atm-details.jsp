<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>
        <c:choose>
            <c:when test="${not empty atm}"><c:out value="${atm.branchName}"/> | CashRadar</c:when>
            <c:otherwise>ATM Not Found | CashRadar</c:otherwise>
        </c:choose>
    </title>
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
    <div class="breadcrumb-row">
        <a href="${pageContext.request.contextPath}/atms/search" class="back-link">&larr; Back to ATM Search</a>
    </div>

    <c:choose>
        <c:when test="${not empty notFoundError}">
            <div class="empty-state-card">
                <h3>ATM Unavailable</h3>
                <p><c:out value="${notFoundError}"/></p>
                <a href="${pageContext.request.contextPath}/" class="btn-primary">Search Active ATMs</a>
            </div>
        </c:when>
        <c:otherwise>
            <section class="search-hero" style="margin-bottom: 1.25rem;">
                <div class="atm-card-top">
                    <div>
                        <span class="atm-code-tag"><c:out value="${atm.atmCode}"/></span>
                        <h1><c:out value="${atm.branchName}"/></h1>
                        <p class="search-subtitle" style="margin-bottom: 0;">
                            <c:out value="${atm.area}"/>, <c:out value="${atm.city}"/>, <c:out value="${atm.state}"/> - <c:out value="${atm.pinCode}"/>
                        </p>
                    </div>
                    <div>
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
                </div>
            </section>

            <section class="details-grid">
                <div class="details-card">
                    <h2>Location &amp; Supported Services</h2>
                    <div class="info-list">
                        <div class="info-row">
                            <span class="info-label">ATM Code</span>
                            <span class="info-value"><c:out value="${atm.atmCode}"/></span>
                        </div>
                        <div class="info-row">
                            <span class="info-label">Address</span>
                            <span class="info-value"><c:out value="${atm.addressLine}"/></span>
                        </div>
                        <div class="info-row">
                            <span class="info-label">Area / Locality</span>
                            <span class="info-value"><c:out value="${atm.area}"/></span>
                        </div>
                        <div class="info-row">
                            <span class="info-label">City &amp; State</span>
                            <span class="info-value"><c:out value="${atm.city}"/>, <c:out value="${atm.state}"/></span>
                        </div>
                        <div class="info-row">
                            <span class="info-label">PIN Code</span>
                            <span class="info-value"><c:out value="${atm.pinCode}"/></span>
                        </div>
                        <div class="info-row">
                            <span class="info-label">Contact</span>
                            <span class="info-value">
                                <c:choose>
                                    <c:when test="${not empty atm.contactDetails}">
                                        <c:out value="${atm.contactDetails}"/>
                                    </c:when>
                                    <c:otherwise>Not Listed</c:otherwise>
                                </c:choose>
                            </span>
                        </div>
                        <div class="info-row">
                            <span class="info-label">Services</span>
                            <span class="info-value">
                                <c:choose>
                                    <c:when test="${not empty atm.supportedServices}">
                                        <div class="service-pills">
                                            <c:forEach var="svcName" items="${atm.supportedServices}">
                                                <span class="service-pill"><c:out value="${svcName}"/></span>
                                            </c:forEach>
                                        </div>
                                    </c:when>
                                    <c:otherwise>No services mapped yet</c:otherwise>
                                </c:choose>
                            </span>
                        </div>
                    </div>

                    <div style="margin-top: 1.5rem;">
                        <sec:authorize access="hasRole('CUSTOMER')">
                            <a href="${pageContext.request.contextPath}/issues/report?atmId=${atm.atmId}" class="btn-primary">
                                Report an Issue with this ATM
                            </a>
                        </sec:authorize>
                        <sec:authorize access="isAnonymous()">
                            <a href="${pageContext.request.contextPath}/login" class="btn-secondary">
                                Sign in to Report an Issue
                            </a>
                        </sec:authorize>
                    </div>
                </div>

                <div class="details-card">
                    <h2>Estimated Cash Availability</h2>
                    <div class="cash-summary-box" style="margin-bottom: 1rem;">
                        <div class="cash-label">Total Estimated Cash</div>
                        <div class="cash-amount-row">
                            <c:choose>
                                <c:when test="${atm.estimatedCash != null}">
                                    <span class="cash-amount" style="font-size: 1.45rem;">
                                        &#8377;<fmt:formatNumber value="${atm.estimatedCash}" type="number" maxFractionDigits="0"/>
                                    </span>
                                </c:when>
                                <c:otherwise>
                                    <span class="cash-unavailable">Not Available / No Update Recorded</span>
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
                                    <span class="badge badge-neutral">Not Available</span>
                                </c:otherwise>
                            </c:choose>
                        </div>
                        <div class="cash-updated-time">
                            Last Updated: <c:out value="${atm.formattedLastUpdated}"/>
                        </div>
                        <c:if test="${not empty atm.remarks}">
                            <div class="cash-updated-time" style="margin-top: 0.35rem;">
                                Remarks: <c:out value="${atm.remarks}"/>
                            </div>
                        </c:if>
                    </div>

                    <c:choose>
                        <c:when test="${not empty atm.denominationBreakdowns}">
                            <table class="denomination-table">
                                <thead>
                                    <tr>
                                        <th>Denomination</th>
                                        <th class="num">Note Count</th>
                                        <th class="num">Estimated Amount</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:forEach var="row" items="${atm.denominationBreakdowns}">
                                        <tr>
                                            <td>&#8377;<c:out value="${row.denominationValue}"/></td>
                                            <td class="num"><c:out value="${row.noteCount}"/></td>
                                            <td class="num">
                                                &#8377;<fmt:formatNumber value="${row.estimatedAmount}" type="number" maxFractionDigits="0"/>
                                            </td>
                                        </tr>
                                    </c:forEach>
                                </tbody>
                            </table>
                        </c:when>
                        <c:otherwise>
                            <p style="color: var(--text-muted); font-size: 0.9rem;">
                                No denomination breakdown is currently recorded for this ATM.
                            </p>
                        </c:otherwise>
                    </c:choose>

                    <div style="margin-top: 1.25rem; display: flex; gap: 0.75rem; flex-wrap: wrap;">
                        <sec:authorize access="hasRole('CUSTOMER')">
                            <a href="${pageContext.request.contextPath}/issues/report?atmId=${atm.atmId}" class="btn-primary">
                                Report an Issue for This ATM
                            </a>
                        </sec:authorize>
                        <sec:authorize access="hasAnyRole('OPS_ADMIN', 'SYS_ADMIN')">
                            <a href="${pageContext.request.contextPath}/admin/cash/update/${atm.atmId}" class="btn-primary">
                                Update Cash Estimate
                            </a>
                            <a href="${pageContext.request.contextPath}/admin/cash/history/${atm.atmId}" class="btn-secondary">
                                Cash History
                            </a>
                        </sec:authorize>
                    </div>
                </div>
            </section>
        </c:otherwise>
    </c:choose>
</main>

<footer class="site-footer">
    CashRadar &mdash; Smart ATM Cash Availability &amp; Locator System
</footer>
</body>
</html>
