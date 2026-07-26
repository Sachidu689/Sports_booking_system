/**
 * customer.js
 * ------------------------------------------------------------------
 * Handles the Home Page (index.html): collects customer name + contact
 * and carries them through the booking flow using sessionStorage
 * (per spec: in-memory state / session storage - never localStorage).
 * ------------------------------------------------------------------
 */

const SESSION_KEYS = {
    CUSTOMER_NAME: "sbs_customerName",
    CUSTOMER_CONTACT: "sbs_customerContact",
    BOOKING_TYPE: "sbs_bookingType",
};

document.addEventListener("DOMContentLoaded", () => {
    const form = document.getElementById("customerForm");
    if (!form) return;

    // Pre-fill if the user already entered their details earlier in this session.
    const nameInput = document.getElementById("customerName");
    const contactInput = document.getElementById("customerContact");
    nameInput.value = sessionStorage.getItem(SESSION_KEYS.CUSTOMER_NAME) || "";
    contactInput.value = sessionStorage.getItem(SESSION_KEYS.CUSTOMER_CONTACT) || "";

    form.addEventListener("submit", (event) => {
        event.preventDefault();
        event.stopPropagation();

        let valid = true;

        if (!Validation.isRequired(nameInput.value)) {
            Validation.setFieldValidity(nameInput, false, "Please enter your name.");
            valid = false;
        } else {
            Validation.setFieldValidity(nameInput, true);
        }

        if (!Validation.isRequired(contactInput.value) || !Validation.isValidContact(contactInput.value)) {
            Validation.setFieldValidity(contactInput, false, "Please enter a valid phone number or email.");
            valid = false;
        } else {
            Validation.setFieldValidity(contactInput, true);
        }

        if (!valid) {
            showErrorAlert("Please correct the highlighted fields.");
            return;
        }

        sessionStorage.setItem(SESSION_KEYS.CUSTOMER_NAME, nameInput.value.trim());
        sessionStorage.setItem(SESSION_KEYS.CUSTOMER_CONTACT, contactInput.value.trim());

        showSuccessAlert("Welcome! Redirecting to booking options...");
        setTimeout(() => {
            window.location.href = "select.html";
        }, 600);
    });
});
