<%@ page contentType="text/html;charset=UTF-8" language="java" %>

<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>

<!DOCTYPE html>
<html lang="en">

<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>Update Cash | CashRadar</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/css/atm.css">
</head>

<body>

<header class="topbar">

    <a class="topbar-brand"
       href="${pageContext.request.contextPath}/">
        CashRadar Admin
    </a>

    <nav class="topbar-nav">

        <a href="${pageContext.request.contextPath}/">Home</a>

        <a href="${pageContext.request.contextPath}/admin/atms">
            ATM Directory
        </a>

        <a href="${pageContext.request.contextPath}/admin/cash/history/${atm.atmId}">
            Cash History
        </a>

        <sec:authorize access="isAuthenticated()">
            <form method="post"
                  action="${pageContext.request.contextPath}/logout"
                  style="display:inline;">

                <sec:csrfInput/>

                <button type="submit" class="btn-logout">
                    Sign Out
                </button>

            </form>
        </sec:authorize>

    </nav>

</header>


<main class="page-container">

    <!-- Page Header -->

    <div class="page-header form-card"
         style="margin-bottom: 1.25rem;">

        <div>

            <h1>
                Manage ATM Cash —
                <c:out value="${atm.atmCode}"/>
            </h1>

            <p class="page-subtitle">

                <c:out value="${atm.branchName}"/>
                &bull;
                <c:out value="${atm.area}"/>,
                <c:out value="${atm.city}"/>
                (
                <c:out value="${atm.pinCode}"/>
                )

            </p>

        </div>

        <a href="${pageContext.request.contextPath}/admin/atms"
           class="btn btn-secondary">

            Back to Directory

        </a>

    </div>


    <!-- Error Message -->

    <c:if test="${not empty errorMessage}">

        <div class="alert alert-error form-card"
             style="margin-bottom: 1rem;">

            <c:out value="${errorMessage}"/>

        </div>

    </c:if>


    <section class="card form-card">

        <p class="subtext"
           style="margin-bottom: 1rem;">

            <strong>Note:</strong>

            Every deposit or withdrawal creates a new cash snapshot.
            Previous cash update history is always preserved.

        </p>


        <form:form method="post"

                   action="${pageContext.request.contextPath}/admin/cash/update/${atm.atmId}"

                   modelAttribute="cashForm">


            <!-- Transaction Type -->

            <div class="form-group">

                <label for="transactionType">
                    Transaction Type
                </label>

                <form:select path="transactionType"
                             id="transactionType"
                             cssClass="form-control">

                    <form:option value=""
                                 label="-- Select Transaction Type --"/>

                    <form:option value="CASH_DEPOSIT"
                                 label="Cash Deposit (Add Notes)"/>

                    <form:option value="CASH_WITHDRAWAL"
                                 label="Cash Withdrawal (Remove Notes)"/>

                </form:select>

                <form:errors path="transactionType"
                             cssClass="field-error"/>

            </div>


            <!-- Transaction Instructions -->

            <div id="transaction-instructions"
                 class="subtext"
                 style="margin-bottom: 1rem;">

                Select a transaction type to continue.

            </div>


            <!-- Denomination Table -->

            <div class="table-wrapper"
                 style="margin-bottom: 1.25rem;">

                <table class="data-table">

                    <thead>

                    <tr>

                        <th>Denomination</th>

                        <th id="note-count-heading">
                            Note Count
                        </th>

                        <th>Transaction Subtotal</th>

                    </tr>

                    </thead>


                    <tbody>

                    <c:forEach var="entry"
                               items="${cashForm.entries}"
                               varStatus="status">

                        <tr>

                            <td>

                                <strong>
                                    &#8377;<c:out value="${entry.denominationValue}"/>
                                </strong>

                                <form:hidden
                                        path="entries[${status.index}].denominationId"/>

                                <form:hidden
                                        path="entries[${status.index}].denominationValue"/>

                            </td>


                            <td>

                                <form:input
                                        path="entries[${status.index}].noteCount"

                                        type="number"

                                        min="0"

                                        step="1"

                                        cssClass="form-control note-count-input"

                                        data-denom="${entry.denominationValue}"

                                        data-row="${status.index}"

                                        style="max-width: 180px;"/>


                                <form:errors
                                        path="entries[${status.index}].noteCount"
                                        cssClass="field-error"/>

                            </td>


                            <td>

                                <strong id="subtotal-${status.index}">
                                    &#8377;0
                                </strong>

                            </td>

                        </tr>

                    </c:forEach>

                    </tbody>


                    <tfoot>

                    <tr>

                        <td colspan="2"
                            style="text-align: right; font-weight: 700;">

                            Total Transaction Amount:

                        </td>

                        <td>

                            <strong id="grand-total"
                                    style="font-size: 1.05rem; color: #065f46;">

                                &#8377;0

                            </strong>

                        </td>

                    </tr>

                    </tfoot>

                </table>

            </div>


            <!-- Remarks -->

            <div class="form-group">

                <label for="remarks">
                    Remarks (Optional)
                </label>

                <form:input path="remarks"
                            id="remarks"
                            cssClass="form-control"
                            placeholder="e.g. Morning replenishment / Cash collection"/>

                <form:errors path="remarks"
                             cssClass="field-error"/>

            </div>


            <!-- Form Actions -->

            <div class="form-actions">

                <a href="${pageContext.request.contextPath}/admin/atms"
                   class="btn btn-secondary">

                    Cancel

                </a>


                <button type="submit"
                        class="btn btn-primary"
                        id="submit-button"
                        disabled>

                    Save Cash Transaction

                </button>

            </div>


        </form:form>

    </section>

</main>


<!-- JavaScript -->

<script>

(function () {

    const transactionType =
        document.getElementById('transactionType');

    const instructions =
        document.getElementById('transaction-instructions');

    const noteHeading =
        document.getElementById('note-count-heading');

    const submitButton =
        document.getElementById('submit-button');


    function formatCurrency(amount) {

        return '\u20B9' + amount.toLocaleString('en-IN');

    }


    function updateTransactionLabels() {

        const type = transactionType.value;

        if (type === 'CASH_DEPOSIT') {

            instructions.textContent =
                'Enter the number of notes being added to the ATM. ' +
                'These notes will be added to the existing cash balance.';

            noteHeading.textContent = 'Notes to Deposit';

            submitButton.textContent = 'Save Cash Deposit';

            submitButton.disabled = false;

        } else if (type === 'CASH_WITHDRAWAL') {

            instructions.textContent =
                'Enter the number of notes being removed from the ATM. ' +
                'You cannot withdraw more notes than are currently available.';

            noteHeading.textContent = 'Notes to Withdraw';

            submitButton.textContent = 'Save Cash Withdrawal';

            submitButton.disabled = false;

        } else {

            instructions.textContent =
                'Select a transaction type to continue.';

            noteHeading.textContent = 'Note Count';

            submitButton.textContent = 'Save Cash Transaction';

            submitButton.disabled = true;

        }

    }


    function recalculateTotals() {

        const inputs =
            document.querySelectorAll('.note-count-input');

        let grandTotal = 0;


        inputs.forEach(function (input) {

            const denomination =
                parseInt(input.getAttribute('data-denom') || '0', 10);

            const rowIndex =
                input.getAttribute('data-row');

            let count =
                parseInt(input.value || '0', 10);


            if (isNaN(count) || count < 0) {

                count = 0;

            }


            const subtotal = denomination * count;

            grandTotal += subtotal;


            const subtotalElement =
                document.getElementById('subtotal-' + rowIndex);


            if (subtotalElement) {

                subtotalElement.textContent =
                    formatCurrency(subtotal);

            }

        });


        const grandTotalElement =
            document.getElementById('grand-total');


        if (grandTotalElement) {

            grandTotalElement.textContent =
                formatCurrency(grandTotal);

        }

    }


    transactionType.addEventListener(
        'change',
        updateTransactionLabels
    );


    document.querySelectorAll('.note-count-input')
        .forEach(function (input) {

            input.addEventListener(
                'input',
                recalculateTotals
            );

        });


    updateTransactionLabels();

    recalculateTotals();

})();

</script>


</body>

</html>