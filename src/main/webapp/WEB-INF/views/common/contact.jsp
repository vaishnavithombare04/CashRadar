<%@ page contentType="text/html;charset=UTF-8" language="java" %>
    <%@ taglib prefix="c" uri="jakarta.tags.core" %>
        <%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>

            <!DOCTYPE html>
            <html lang="en">

            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <title>Contact Us | CashRadar</title>

                <link rel="stylesheet" href="${pageContext.request.contextPath}/css/atm-search.css">

                <style>
                    .contact-container {
                        max-width: 1050px;
                        margin: 45px auto;
                        padding: 0 20px;
                    }

                    .contact-heading {
                        text-align: center;
                        margin-bottom: 35px;
                    }

                    .contact-heading h1 {
                        color: #102b46;
                        font-size: 2.2rem;
                        margin-bottom: 12px;
                    }

                    .contact-heading p {
                        color: #64748b;
                        font-size: 1rem;
                    }

                    .contact-layout {
                        display: grid;
                        grid-template-columns: 1fr 1fr;
                        gap: 24px;
                    }

                    .contact-card {
                        background: #fff;
                        border: 1px solid #dce4ed;
                        border-radius: 14px;
                        padding: 28px;
                        box-shadow: 0 5px 18px rgba(15, 39, 65, 0.06);
                    }

                    .contact-card h2 {
                        color: #102b46;
                        font-size: 1.3rem;
                        margin: 0 0 22px;
                    }

                    .contact-item {
                        display: flex;
                        gap: 16px;
                        align-items: flex-start;
                        padding: 17px 0;
                        border-bottom: 1px solid #edf1f5;
                    }

                    .contact-item:last-child {
                        border-bottom: none;
                    }

                    .contact-icon {
                        width: 43px;
                        height: 43px;
                        min-width: 43px;
                        display: flex;
                        align-items: center;
                        justify-content: center;
                        background: #eaf1f8;
                        color: #123b60;
                        border-radius: 10px;
                        font-size: 20px;
                    }

                    .contact-item h3 {
                        margin: 0 0 6px;
                        color: #263d53;
                        font-size: 1rem;
                    }

                    .contact-item p {
                        margin: 0;
                        color: #64748b;
                        line-height: 1.6;
                        font-size: 0.94rem;
                        overflow-wrap: anywhere;
                    }

                    .contact-item a {
                        color: #174e7b;
                        text-decoration: none;
                    }

                    .contact-item a:hover {
                        text-decoration: underline;
                    }

                    .contact-note {
                        margin-top: 22px;
                        padding: 18px;
                        background: #f1f5f9;
                        border-left: 4px solid #174e7b;
                        border-radius: 6px;
                        color: #526579;
                        line-height: 1.7;
                        font-size: 0.92rem;
                    }

                    .contact-intro {
                        color: #64748b;
                        line-height: 1.8;
                        margin-bottom: 18px;
                    }

                    .contact-highlight {
                        margin-top: 20px;
                        background: #102b46;
                        color: #fff;
                        padding: 22px;
                        border-radius: 12px;
                    }

                    .contact-highlight h3 {
                        margin: 0 0 9px;
                        font-size: 1.05rem;
                    }

                    .contact-highlight p {
                        margin: 0;
                        color: #d6e3ef;
                        line-height: 1.7;
                        font-size: 0.92rem;
                    }

                    @media (max-width: 700px) {
                        .contact-layout {
                            grid-template-columns: 1fr;
                        }

                        .contact-heading h1 {
                            font-size: 1.8rem;
                        }

                        .contact-card {
                            padding: 21px;
                        }

                        .contact-container {
                            margin: 28px auto;
                        }
                    }
                </style>
            </head>

            <body>

                <header class="site-header">
                    <div>
                        <a href="${pageContext.request.contextPath}/" class="brand-link">CashRadar</a>
                        <span class="brand-tagline">
                            Smart ATM Cash Availability &amp; Locator
                        </span>
                    </div>

                    <nav class="nav-links">
                        <a href="${pageContext.request.contextPath}/">Find ATMs</a>

                        <a href="${pageContext.request.contextPath}/about">About</a>

                        <a href="${pageContext.request.contextPath}/contact" class="active-link">Contact</a>

                        <sec:authorize access="hasRole('CUSTOMER')">
                            <a href="${pageContext.request.contextPath}/issues/my">
                                My Complaints
                            </a>
                        </sec:authorize>

                        <sec:authorize access="hasAnyRole('OPS_ADMIN', 'SYS_ADMIN')">
                            <a href="${pageContext.request.contextPath}/admin/dashboard">
                                Admin Dashboard
                            </a>
                        </sec:authorize>

                        <sec:authorize access="isAnonymous()">
                            <a href="${pageContext.request.contextPath}/login">Sign In</a>
                            <a href="${pageContext.request.contextPath}/register">Register</a>
                        </sec:authorize>

                        <sec:authorize access="isAuthenticated()">
                            <span class="nav-user-pill">
                                <sec:authentication property="name" />
                            </span>

                            <form method="post" action="${pageContext.request.contextPath}/logout"
                                style="display:inline;">
                                <sec:csrfInput />
                                <button type="submit" class="btn-nav-logout">
                                    Sign Out
                                </button>
                            </form>
                        </sec:authorize>
                    </nav>
                </header>

                <main class="contact-container">

                    <section class="contact-heading">
                        <h1>Get in Touch</h1>
                        <p>
                            Have questions about CashRadar?
                            We're here to help with support and project-related inquiries.
                        </p>
                    </section>

                    <section class="contact-layout">

                        <div class="contact-card">
                            <h2>Contact Information</h2>

                            <div class="contact-item">
                                <div class="contact-icon">✉</div>
                                <div>
                                    <h3>Email Support</h3>
                                    <p>
                                        <a href="mailto:support@cashradar.local">
                                            cashradar@gmail.com
                                        </a>
                                    </p>
                                </div>
                            </div>

                            <div class="contact-item">
                                <div class="contact-icon">☎</div>
                                <div>
                                    <h3>Helpline</h3>
                                    <p>+91-987654321</p>
                                </div>
                            </div>

                            <div class="contact-item">
                                <div class="contact-icon">⌖</div>
                                <div>
                                    <h3>Campus Address</h3>
                                    <p>CDAC MUMBAI, KHARGAHR</p>
                                </div>
                            </div>

                            <div class="contact-note">
                                <strong>Need assistance?</strong>
                                <p>
                                    For questions or assistance related to ATM availability,
                                    cash updates, or account access, please use our
                                    available support contact details.
                                </p>
                            </div>
                        </div>

                        <div class="contact-card">
                            <h2>We're Here to Help</h2>

                            <p class="contact-intro">
                                CashRadar is designed to make finding ATMs and checking
                                cash availability easier and more convenient.
                            </p>

                            <p class="contact-intro">
                                Whether you are a customer looking for ATM information
                                or an administrator managing ATM operations, we aim
                                to provide a simple and reliable experience.
                            </p>

                            <div class="contact-highlight">
                                <h3>CashRadar Support</h3>
                                <p>
                                    Smart ATM Cash Availability &amp; Locator System.
                                    Making ATM information more accessible,
                                    transparent and convenient.
                                </p>
                            </div>

                            <div class="contact-note">
                                <strong>Project Information</strong>
                                <p>
                                    CashRadar is an academic project developed to
                                    demonstrate ATM management, cash availability
                                    monitoring, user management and secure access.
                                </p>
                            </div>
                        </div>

                    </section>

                </main>

                <footer class="site-footer">
                    CashRadar &mdash; Smart ATM Cash Availability &amp; Locator System
                </footer>

            </body>

            </html>