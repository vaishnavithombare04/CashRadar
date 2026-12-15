<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Update Cash Estimate | CashRadar</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/atm.css">
</head>
<body>
<header class="topbar">
    <a class="topbar-brand" href="${pageContext.request.contextPath}/">CashRadar Admin</a>
    <nav class="topbar-nav">
        <a href="${pageContext.request.contextPath}/">Home</a>
        <a href="${pageContext.request.contextPath}/admin/atms">ATM Directory</a>
        <a href="${pageContext.request.contextPath}/admin/cash/history/${atm.atmId}">Cash History</a>
        <sec:authorize access="isAuthenticated()">
            <form method="post" action="${pageContext.request.contextPath}/logout" style="display:inline;">
                <sec:csrfInput/>
                <button type="submit" class="btn-logout">Sign Out</button>
            </form>
        </sec:authorize>
    </nav>
</header>

<main class="page-container">
    <div class="page-header form-card" style="margin-bottom: 1.25rem;">
        <div>
            <h1>Update Estimated Cash &mdash; <c:out value="${atm.atmCode}"/></h1>
            <p class="page-subtitle">
                <c:out value="${atm.branchName}"/> &bull; <c:out value="${atm.area}"/>, <c:out value="${atm.city}"/> (<c:out value="${atm.pinCode}"/>)
            </p>
        </div>
        <a href="${pageContext.request.contextPath}/admin/atms" class="btn btn-secondary">Back to Directory</a>
    </div>

    <c:if test="${not empty errorMessage}">
        <div class="alert alert-error form-card" style="margin-bottom: 1rem;">
            <c:out value="${errorMessage}"/>
        </div>
    </c:if>

    <section class="card form-card">
        <p class="subtext" style="margin-bottom: 1rem;">
            <strong>Note:</strong> Entered values are stored as a new <em>estimated</em> cash snapshot. Previous cash update history is always preserved.
        </p>

        <form:form method="post"
                   action="${pageContext.request.contextPath}/admin/cash/update/${atm.atmId}"
                   modelAttribute="cashForm">
            <div class="table-wrapper" style="margin-bottom: 1.25rem;">
                <table class="data-table">
                    <thead>
                    <tr>
                        <th>Denomination</th>
                        <th>Note Count (Whole Number &ge; 0)</th>
                        <th>Estimated Subtotal</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach var="entry" items="${cashForm.entries}" varStatus="status">
                        <tr>
                            <td>
                                <strong>&#8377;<c:out value="${entry.denominationValue}"/></strong>
                                <form:hidden path="entries[${status.index}].denominationId"/>
                                <form:hidden path="entries[${status.index}].denominationValue"/>
                            </td>
                            <td>
                                <form:input path="entries[${status.index}].noteCount"
                                            type="number"
                                            min="0"
                                            step="1"
                                            cssClass="form-control note-count-input"
                                            data-denom="${entry.denominationValue}"
                                            data-row="${status.index}"
                                            style="max-width: 180px;"/>
                                <form:errors path="entries[${status.index}].noteCount" cssClass="field-error"/>
                            </td>
                            <td>
                                <strong id="subtotal-${status.index}">&#8377;0</strong>
                            </td>
                        </tr>
                    </c:forEach>
                    </tbody>
                    <tfoot>
                    <tr>
                        <td colspan="2" style="text-align: right; font-weight: 700;">Total Estimated Cash:</td>
                        <td><strong id="grand-total" style="font-size: 1.05rem; color: #065f46;">&#8377;0</strong></td>
                    </tr>
                    </tfoot>
                </table>
            </div>

            <div class="form-group">
                <label for="remarks">Remarks (Optional)</label>
                <form:input path="remarks" id="remarks" cssClass="form-control"
                            placeholder="e.g. Morning replenishment / Manual verification"/>
                <form:errors path="remarks" cssClass="field-error"/>
            </div>

            <div class="form-actions">
                <a href="${pageContext.request.contextPath}/admin/atms" class="btn btn-secondary">Cancel</a>
                <button type="submit" class="btn btn-primary">Save Cash Estimate</button>
            </div>
        </form:form>
    </section>
</main>

<script>
    (function () {
        function recalculateTotals() {
            var inputs = document.querySelectorAll('.note-count-input');
            var grandTotal = 0;
            inputs.forEach(function (input) {
                var denom = parseInt(input.getAttribute('data-denom') || '0', 10);
                var rowIdx = input.getAttribute('data-row');
                var count = parseInt(input.value || '0', 10);
                if (isNaN(count) || count < 0) {
                    count = 0;
                }
                var subtotal = denom * count;
                grandTotal += subtotal;
                var subEl = document.getElementById('subtotal-' + rowIdx);
                if (subEl) {
                    subEl.textContent = '\u20B9' + subtotal.toLocaleString('en-IN');
                }
            });
            var grandEl = document.getElementById('grand-total');
            if (grandEl) {
                grandEl.textContent = '\u20B9' + grandTotal.toLocaleString('en-IN');
            }
        }

        document.querySelectorAll('.note-count-input').forEach(function (input) {
            input.addEventListener('input', recalculateTotals);
        });
        recalculateTotals();
    })();
</script>
</body>
</html>

