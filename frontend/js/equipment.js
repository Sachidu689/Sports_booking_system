/**
 * equipment.js
 * ------------------------------------------------------------------
 * Handles the Equipment Rental form (equipment-form.html):
 * Equipment Type, Quantity, Security Deposit, Expected Return Date.
 * ------------------------------------------------------------------
 */

document.addEventListener("DOMContentLoaded", () => {
    const customerName = sessionStorage.getItem(SESSION_KEYS.CUSTOMER_NAME);
    const customerContact = sessionStorage.getItem(SESSION_KEYS.CUSTOMER_CONTACT);

    if (!customerName || !customerContact) {
        window.location.href = "index.html";
        return;
    }

    document.getElementById("summaryCustomerName").textContent = customerName;
    document.getElementById("summaryCustomerContact").textContent = customerContact;

    const form = document.getElementById("equipmentForm");

    const equipmentTypeInput = document.getElementById("equipmentType");
    const quantityInput = document.getElementById("quantity");
    const depositInput = document.getElementById("securityDeposit");
    const returnDateInput = document.getElementById("expectedReturnDate");

    form.addEventListener("submit", async (event) => {
        event.preventDefault();
        event.stopPropagation();

        if (!validateEquipmentForm()) {
            showErrorAlert("Please correct the highlighted fields.");
            return;
        }

        const payload = {
            bookingType: "EQUIPMENT",
            customerName,
            customerContact,
            paymentStatus: "PENDING",
            equipmentType: equipmentTypeInput.value.trim(),
            quantity: Number(quantityInput.value),
            securityDeposit: Number(depositInput.value),
            expectedReturnDate: returnDateInput.value,
        };

        try {
            await BookingAPI.createBooking(payload);
            showSuccessAlert("Equipment booking created successfully!");
            form.reset();
            setTimeout(() => {
                window.location.href = "my-bookings.html";
            }, 700);
        } catch (err) {
            showErrorAlert(err.message || "Failed to create equipment booking.");
        }
    });

    function validateEquipmentForm() {
        let valid = true;

        if (!Validation.isRequired(equipmentTypeInput.value)) {
            Validation.setFieldValidity(equipmentTypeInput, false, "Please select an equipment type.");
            valid = false;
        } else {
            Validation.setFieldValidity(equipmentTypeInput, true);
        }

        if (!Validation.isPositiveNumber(quantityInput.value)) {
            Validation.setFieldValidity(quantityInput, false, "Quantity must be a positive number.");
            valid = false;
        } else {
            Validation.setFieldValidity(quantityInput, true);
        }

        if (!Validation.isNonNegativeNumber(depositInput.value)) {
            Validation.setFieldValidity(depositInput, false, "Security deposit must be zero or a positive amount.");
            valid = false;
        } else {
            Validation.setFieldValidity(depositInput, true);
        }

        if (!Validation.isFutureOrTodayDate(returnDateInput.value)) {
            Validation.setFieldValidity(returnDateInput, false, "Please choose today or a future return date.");
            valid = false;
        } else {
            Validation.setFieldValidity(returnDateInput, true);
        }

        return valid;
    }
});
