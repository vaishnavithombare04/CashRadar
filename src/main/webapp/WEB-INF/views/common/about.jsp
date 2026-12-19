<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>About Us | CashRadar</title>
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
        <a href="${pageContext.request.contextPath}/about" class="active-link">About</a>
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
    <section class="search-hero" style="margin-bottom: 1.5rem;">
        <h1>About Us</h1>
        <p class="search-subtitle">The People Behind CashRadar</p>

        <div style="margin-top: 1.25rem; line-height: 1.75; color: var(--text-main);">
            <p>
                CashRadar is a collaborative project built with a shared vision of making ATM services more accessible,
                transparent and convenient. We wanted to address a common problem people face: visiting an ATM without
                knowing whether it is operational or has sufficient cash available.
            </p>
            <p style="margin-top: 0.85rem;">
                Through this project, we brought together different ideas, technical skills and development efforts to
                build a platform that helps users find ATMs, explore available services, check estimated cash
                availability and report issues.
            </p>
            <p style="margin-top: 0.85rem;">
                Behind every feature is the effort of a team member who contributed their knowledge, time and
                dedication to making the system work.
            </p>
        </div>
    </section>

    <section style="margin-bottom: 1.5rem;">
        <div class="section-header">
            <h2>Meet Our Team</h2>
        </div>

        <div class="atm-grid">
            <article class="atm-card">
                <div>
                    <h3 class="atm-branch-title" style="margin-bottom: 0.75rem;">Deepak Battula</h3>
                    <p style="line-height: 1.7; color: var(--text-main); font-size: 0.94rem;">
                        I worked on building the core ATM management functionality that allows administrators to add,
                        update, activate and deactivate ATM records. I also worked on connecting ATMs with their
                        supported banking services, making it easier to manage and display the services available at
                        each location.
                    </p>
                    <p style="line-height: 1.7; color: var(--text-main); font-size: 0.94rem; margin-top: 0.75rem;">
                        One of the interesting parts of my contribution was developing the Cash Freshness Indicator,
                        which helps users understand whether the displayed cash information is recently updated,
                        outdated or unavailable. I also contributed to the dashboard and user management features,
                        helping administrators monitor important information and manage users efficiently.
                    </p>
                    <p style="line-height: 1.7; color: var(--text-main); font-size: 0.94rem; margin-top: 0.75rem;">
                        Through this experience, I got the opportunity to work with Java, Spring Boot, Hibernate, MySQL
                        and JSP while understanding how different parts of a real-world application connect and work
                        together.
                    </p>
                </div>
            </article>

            <article class="atm-card">
                <div>
                    <h3 class="atm-branch-title" style="margin-bottom: 0.75rem;">Vaishnavi Thombare</h3>
                    <p style="line-height: 1.7; color: var(--text-main); font-size: 0.94rem;">
                        I focused on the foundation that makes CashRadar secure and functional. I worked on the
                        authentication and authorization system, allowing different users to access the application
                        according to their roles. This included registration, login, password security and controlling
                        access to administrative features.
                    </p>
                    <p style="line-height: 1.7; color: var(--text-main); font-size: 0.94rem; margin-top: 0.75rem;">
                        I also contributed to ATM service management, helping define and manage the banking services
                        supported by different ATMs. Another important part of my work was cash availability management,
                        where administrators can enter denomination-wise note counts and the system calculates the
                        estimated cash available at an ATM.
                    </p>
                    <p style="line-height: 1.7; color: var(--text-main); font-size: 0.94rem; margin-top: 0.75rem;">
                        Working on these features helped me understand how security, database operations and business
                        logic come together to build a reliable application.
                    </p>
                </div>
            </article>

            <article class="atm-card">
                <div>
                    <h3 class="atm-branch-title" style="margin-bottom: 0.75rem;">Rohit Katkar</h3>
                    <p style="line-height: 1.7; color: var(--text-main); font-size: 0.94rem;">
                        I worked on features that directly improve the experience of people using CashRadar. My
                        contribution included developing the ATM search and locator functionality, allowing users to find
                        ATMs using location-based information and explore their details.
                    </p>
                    <p style="line-height: 1.7; color: var(--text-main); font-size: 0.94rem; margin-top: 0.75rem;">
                        I also contributed to the Cash Freshness Indicator, helping users understand how recent the
                        displayed cash information is. In addition, I worked on the issue reporting system, where
                        customers can report ATM-related problems and track their complaint status.
                    </p>
                    <p style="line-height: 1.7; color: var(--text-main); font-size: 0.94rem; margin-top: 0.75rem;">
                        I also contributed to the reporting functionality, which helps administrators understand ATM
                        operations, cash estimates, complaints and other important activities through organized reports.
                    </p>
                    <p style="line-height: 1.7; color: var(--text-main); font-size: 0.94rem; margin-top: 0.75rem;">
                        This journey gave me practical experience in developing user-focused features and understanding
                        how information flows between the frontend, backend and database.
                    </p>
                </div>
            </article>
        </div>
    </section>

    <section class="search-hero" style="margin-bottom: 1.5rem;">
        <h2 style="color: var(--navy-primary); margin-bottom: 0.75rem;">Building Something Together</h2>
        <div style="line-height: 1.75; color: var(--text-main);">
            <p>
                CashRadar is more than just a collection of features. It represents our teamwork, problem-solving
                approach and willingness to learn by building something practical.
            </p>
            <p style="margin-top: 0.85rem;">
                Each of us worked on different parts of the application, but our contributions came together to create
                one integrated system. From securing user accounts to managing ATMs, tracking cash information and
                generating reports, every part plays a role in the overall experience.
            </p>
            <p style="margin-top: 1rem; font-weight: 700; color: var(--navy-primary);">
                Our vision is simple: Help people find ATMs smarter, understand cash availability better and save
                valuable time.
            </p>
            <h3 style="margin-top: 0.75rem; color: var(--accent-blue);">
                CashRadar &mdash; Find ATMs smarter. Check availability. Save time.
            </h3>
        </div>
    </section>
</main>

<footer class="site-footer">
    CashRadar &mdash; Smart ATM Cash Availability &amp; Locator System
</footer>
</body>
</html>
