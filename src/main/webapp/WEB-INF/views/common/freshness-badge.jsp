<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- Reusable Cash Freshness Badge fragment (expects param.status and optional param.updatedAt) --%>
<c:choose>
    <c:when test="${param.status == 'RECENTLY_UPDATED'}">
        <span class="badge badge-success">Recently Updated</span>
    </c:when>
    <c:when test="${param.status == 'OUTDATED'}">
        <span class="badge badge-warning">Update May Be Old</span>
    </c:when>
    <c:otherwise>
        <span class="badge badge-neutral">Not Available / No Update Recorded</span>
    </c:otherwise>
</c:choose>
<c:if test="${not empty param.updatedAt}">
    <span class="cash-updated-time">Last Updated: <c:out value="${param.updatedAt}"/></span>
</c:if>
