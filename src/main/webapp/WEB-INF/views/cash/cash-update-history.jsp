<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Cash Update History | CashRadar</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/atm.css">
</head>
<body>
<header class="topbar">
    <a class="topbar-brand" href="${pageContext.request.contextPath}/">CashRadar Admin</a>
    <nav class="topbar-nav">
        <a href="${pageContext.request.contextPath}/">Home</a>
        <a href="${pageContext.request.contextPath}/admin/atms">ATM Directory</a>
        <a href="${pageContext.request.contextPath}/admin/cash/update/${atm.atmId}">Update Cash</a>
        <sec:authorize access="isAuthenticated()">
            <form method="post" action="${pageContext.request.contextPath}/logout" style="display:inline;">
                <sec:csrfInput/>
                <button type="submit" class="btn-logout">Sign Out</button>
            </form>
        </sec:authorize>
    </nav>
</header>

<main class="page-container">
    <div class="page-header">
        <div>
            <h1>Cash Update History &mdash; <c:out value="${atm.atmCode}"/></h1>
            <p class="page-subtitle">
                <c:out value="${atm.branchName}"/> &bull; <c:out value="${atm.area}"/>, <c:out value="${atm.city}"/>
            </p>
        </div>
        <div style="display: flex; gap: 0.6rem; flex-wrap: wrap;">
            <a href="${pageContext.request.contextPath}/admin/cash/update/${atm.atmId}" class="btn btn-primary">+ New Cash Update</a>
            <a href="${pageContext.request.contextPath}/admin/atms" class="btn btn-secondary">Back to Directory</a>
        </div>
    </div>

    <c:if test="${not empty successMessage}">
        <div class="alert alert-success"><c:out value="${successMessage}"/></div>
    </c:if>

    <section class="card" style="padding: 1.1rem 1.25rem; margin-bottom: 1.25rem;">
        <div style="display: flex; justify-content: space-between; align-items: center; flex-wrap: wrap; gap: 1rem;">
            <div>
                <div class="subtext">Latest Recorded Estimate</div>
                <c:choose>
                    <c:when test="${latestUpdate != null}">
                        <div style="font-size: 1.35rem; font-weight: 700; color: #0f2942;">
                            &#8377;<fmt:formatNumber value="${latestUpdate.totalEstimatedCash}" type="number" maxFractionDigits="0"/>
                        </div>
                        <div class="subtext">Last Updated: <c:out value="${latestUpdate.updateTime}"/></div>
                    </c:when>
                    <c:otherwise>
                        <div style="font-size: 1.1rem; font-weight: 600; color: #6b7280;">
                            Not Available / No Update Recorded
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>
            <div>
                <c:choose>
                    <c:when test="${freshnessStatus == 'RECENTLY_UPDATED'}">
                        <span class="badge badge-active">Recently Updated</span>
                    </c:when>
                    <c:when test="${freshnessStatus == 'OUTDATED'}">
                        <span class="badge badge-warning">Update May Be Old</span>
                    </c:when>
                    <c:otherwise>
                        <span class="badge badge-muted">No Update Recorded</span>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
    </section>

    <section class="card">
        <div class="table-wrapper">
            <table class="data-table">
                <thead>
                <tr>
                    <th>Update Time</th>
                    <th>Total Estimated Cash</th>
                    <th>Denomination Breakdown</th>
                    <th>Updated By</th>
                    <th>Remarks</th>
                </tr>
                </thead>
                <tbody>
                <c:choose>
                    <c:when test="${empty history}">
                        <tr>
                            <td colspan="5" style="text-align:center; padding:2rem; color:#6b7280;">
                                No cash updates recorded for this ATM yet. Click <strong>+ New Cash Update</strong> to add one.
                            </td>
                        </tr>
                    </c:when>
                    <c:otherwise>
                        <c:forEach var="item" items="${history}">
                            <tr>
                                <td><c:out value="${item.updateTime}"/></td>
                                <td>
                                    <strong>&#8377;<fmt:formatNumber value="${item.totalEstimatedCash}" type="number" maxFractionDigits="0"/></strong>
                                </td>
                                <td>
                                    <c:forEach var="d" items="${item.details}">
                                        <span class="badge badge-muted" style="margin-right: 0.25rem;">
                                            &#8377;<c:out value="${d.denomination.denominationValue}"/> &times; <c:out value="${d.noteCount}"/>
                                            = &#8377;<fmt:formatNumber value="${d.estimatedAmount}" type="number" maxFractionDigits="0"/>
                                        </span>
                                    </c:forEach>
                                </td>
                                <td>
                                    <c:choose>
                                        <c:when test="${item.updatedBy != null}">
                                            <c:out value="${item.updatedBy.fullName}"/>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="subtext">System / Seed</span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                                <td><c:out value="${empty item.remarks ? '—' : item.remarks}"/></td>
                            </tr>
                        </c:forEach>
                    </c:otherwise>
                </c:choose>
                </tbody>
            </table>
        </div>
    </section>
</main>
</body>
</html>

