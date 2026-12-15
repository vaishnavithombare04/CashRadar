<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<header class="topbar">
    <div class="topbar-left">
        <a href="${pageContext.request.contextPath}/" class="topbar-brand">CashRadar</a>
        <span class="topbar-tagline">Smart ATM Cash Availability &amp; Locator</span>
    </div>
    <div class="topbar-right">
        <jsp:include page="/WEB-INF/views/common/navbar.jsp"/>
        <sec:authorize access="isAuthenticated()">
            <span class="nav-user-pill"><sec:authentication property="name"/></span>
            <form method="post" action="${pageContext.request.contextPath}/logout" style="display:inline;">
                <sec:csrfInput/>
                <button type="submit" class="btn-logout">Sign Out</button>
            </form>
        </sec:authorize>
    </div>
</header>
