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
    <title>ATM Search Results | CashRadar</title>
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
        <h1>ATM Search Results</h1>
        <p class="search-subtitle">Refine your location, status, or service filters below.</p>

        <form:form method="get"
                   action="${pageContext.request.contextPath}/atms/search"
                   modelAttribute="criteria">
            <div class="filter-grid">
                <div class="form-group">
                    <label for="city">City</label>
                    <form:input path="city" id="city" cssClass="form-control" placeholder="e.g., Pune"/>
                    <form:errors path="city" cssClass="field-error"/>
                </div>

                <div class="form-group">
                    <label for="area">Area / Locality</label>
                    <form:input path="area" id="area" cssClass="form-control" placeholder="e.g., Kothrud"/>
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
                <button type="submit" class="btn-primary">Apply Filters</button>
                <a href="${pageContext.request.contextPath}/" class="btn-secondary">Reset Search</a>
            </div>
        </form:form>
    </section>

    <section>
        <div class="section-header">
            <h2>Matching Active ATMs</h2>
            <span class="result-count-text">
                <c:out value="${resultsPage.totalElements}"/> ATM(s) found
                <c:if test="${resultsPage.totalPages > 0}">
                    &bull; Page <c:out value="${resultsPage.number + 1}"/> of <c:out value="${resultsPage.totalPages}"/>
                </c:if>
            </span>
        </div>

        <c:choose>
            <c:when test="${empty resultsPage.content}">
                <div class="empty-state-card">
                    <h3>No Matching Active ATMs Found</h3>
                    <p>
                        We could not find any active ATMs matching your search criteria.
                        Try clearing a filter, selecting &ldquo;All Statuses&rdquo;, or searching a broader city or area.
                    </p>
                    <a href="${pageContext.request.contextPath}/" class="btn-primary">Start a New Search</a>
                </div>
            </c:when>
            <c:otherwise>
                <div class="atm-grid">
                    <c:forEach var="atm" items="${resultsPage.content}">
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

                <c:if test="${resultsPage.totalPages > 1}">
                    <nav class="pagination-bar" aria-label="ATM Search Pagination">
                        <span class="result-count-text">
                            Showing page <c:out value="${resultsPage.number + 1}"/> of <c:out value="${resultsPage.totalPages}"/>
                        </span>

                        <div class="pagination-links">
                            <c:url var="prevUrl" value="/atms/search">
                                <c:param name="page" value="${resultsPage.number - 1}"/>
                                <c:param name="size" value="${criteria.size}"/>
                                <c:if test="${not empty criteria.city}"><c:param name="city" value="${criteria.city}"/></c:if>
                                <c:if test="${not empty criteria.area}"><c:param name="area" value="${criteria.area}"/></c:if>
                                <c:if test="${not empty criteria.pinCode}"><c:param name="pinCode" value="${criteria.pinCode}"/></c:if>
                                <c:param name="operationalStatus" value="${criteria.operationalStatus != null ? criteria.operationalStatus.name() : ''}"/>
                                <c:forEach var="sid" items="${criteria.serviceIds}">
                                    <c:param name="serviceIds" value="${sid}"/>
                                </c:forEach>
                            </c:url>

                            <a href="${prevUrl}" class="page-link ${resultsPage.first ? 'disabled' : ''}">
                                &laquo; Previous
                            </a>

                            <c:forEach var="i" begin="0" end="${resultsPage.totalPages - 1}">
                                <c:url var="numUrl" value="/atms/search">
                                    <c:param name="page" value="${i}"/>
                                    <c:param name="size" value="${criteria.size}"/>
                                    <c:if test="${not empty criteria.city}"><c:param name="city" value="${criteria.city}"/></c:if>
                                    <c:if test="${not empty criteria.area}"><c:param name="area" value="${criteria.area}"/></c:if>
                                    <c:if test="${not empty criteria.pinCode}"><c:param name="pinCode" value="${criteria.pinCode}"/></c:if>
                                    <c:param name="operationalStatus" value="${criteria.operationalStatus != null ? criteria.operationalStatus.name() : ''}"/>
                                    <c:forEach var="sid" items="${criteria.serviceIds}">
                                        <c:param name="serviceIds" value="${sid}"/>
                                    </c:forEach>
                                </c:url>
                                <a href="${numUrl}" class="page-link ${i == resultsPage.number ? 'active' : ''}">
                                    <c:out value="${i + 1}"/>
                                </a>
                            </c:forEach>

                            <c:url var="nextUrl" value="/atms/search">
                                <c:param name="page" value="${resultsPage.number + 1}"/>
                                <c:param name="size" value="${criteria.size}"/>
                                <c:if test="${not empty criteria.city}"><c:param name="city" value="${criteria.city}"/></c:if>
                                <c:if test="${not empty criteria.area}"><c:param name="area" value="${criteria.area}"/></c:if>
                                <c:if test="${not empty criteria.pinCode}"><c:param name="pinCode" value="${criteria.pinCode}"/></c:if>
                                <c:param name="operationalStatus" value="${criteria.operationalStatus != null ? criteria.operationalStatus.name() : ''}"/>
                                <c:forEach var="sid" items="${criteria.serviceIds}">
                                    <c:param name="serviceIds" value="${sid}"/>
                                </c:forEach>
                            </c:url>

                            <a href="${nextUrl}" class="page-link ${resultsPage.last ? 'disabled' : ''}">
                                Next &raquo;
                            </a>
                        </div>
                    </nav>
                </c:if>
            </c:otherwise>
        </c:choose>
    </section>
</main>

<footer class="site-footer">
    CashRadar &mdash; Smart ATM Cash Availability &amp; Locator System
</footer>
</body>
</html>
