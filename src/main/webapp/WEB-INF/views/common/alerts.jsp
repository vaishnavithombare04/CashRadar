<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:if test="${not empty successMessage}">
    <div class="alert alert-success"><c:out value="${successMessage}"/></div>
</c:if>
<c:if test="${not empty errorMessage}">
    <div class="alert alert-error"><c:out value="${errorMessage}"/></div>
</c:if>
<c:if test="${not empty infoMessage}">
    <div class="alert alert-info"><c:out value="${infoMessage}"/></div>
</c:if>
