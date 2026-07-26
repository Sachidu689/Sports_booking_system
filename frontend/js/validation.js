/**
 * validation.js
 * ------------------------------------------------------------------
 * Shared, reusable client-side validation helpers used by customer.js,
 * equipment.js and playground.js before any fetch() call is made.
 * ------------------------------------------------------------------
 */

const Validation = {
    isRequired(value) {
        return value !== null && value !== undefined && String(value).trim().length > 0;
    },

    isPositiveNumber(value) {
        const n = Number(value);
        return !Number.isNaN(n) && n > 0;
    },

    isNonNegativeNumber(value) {
        const n = Number(value);
        return !Number.isNaN(n) && n >= 0;
    },

    isValidContact(value) {
        // Accepts phone numbers or email addresses.
        const phonePattern = /^[+]?[\d\s\-()]{7,15}$/;
        const emailPattern = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
        return phonePattern.test(value.trim()) || emailPattern.test(value.trim());
    },

    isFutureOrTodayDate(value) {
        if (!value) return false;
        const inputDate = new Date(value);
        const today = new Date();
        today.setHours(0, 0, 0, 0);
        return inputDate >= today;
    },

    /**
     * Applies/removes Bootstrap's is-invalid class and toggles the associated
     * .invalid-feedback message for a given input element.
     */
    setFieldValidity(inputEl, isValid, message) {
        if (!inputEl) return;
        inputEl.classList.toggle("is-invalid", !isValid);
        inputEl.classList.toggle("is-valid", isValid);
        const feedback = inputEl.parentElement.querySelector(".invalid-feedback");
        if (feedback && message) {
            feedback.textContent = message;
        }
    },
};
