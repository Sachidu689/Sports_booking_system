/**
 * playground.js
 * ------------------------------------------------------------------
 * Handles the Playground/Court Booking form (playground-form.html):
 * Court Type, Time Slot, Duration Hours, Lighting Charges.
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

    const form = document.getElementById("playgroundForm");

    const courtTypeInput = document.getElementById("courtType");
    const timeSlotInput = document.getElementById("timeSlot");
    const durationInput = document.getElementById("durationHours");
    const lightingInput = document.getElementById("lightingCharges");

    form.addEventListener("submit", async (event) => {
        event.preventDefault();
        event.stopPropagation();

        if (!validatePlaygroundForm()) {
            showErrorAlert("Please correct the highlighted fields.");
            return;
        }

        const payload = {
            bookingType: "PLAYGROUND",
            customerName,
            customerContact,
            paymentStatus: "PENDING",
            courtType: courtTypeInput.value.trim(),
            timeSlot: timeSlotInput.value,
            durationHours: Number(durationInput.value),
            lightingCharges: Number(lightingInput.value),
        };

        try {
            await BookingAPI.createBooking(payload);
            showSuccessAlert("Playground booking created successfully!");
            form.reset();
            setTimeout(() => {
                window.location.href = "my-bookings.html";
            }, 700);
        } catch (err) {
            showErrorAlert(err.message || "Failed to create playground booking.");
        }
    });

    function validatePlaygroundForm() {
        let valid = true;

        if (!Validation.isRequired(courtTypeInput.value)) {
            Validation.setFieldValidity(courtTypeInput, false, "Please select a court type.");
            valid = false;
        } else {
            Validation.setFieldValidity(courtTypeInput, true);
        }

        if (!Validation.isRequired(timeSlotInput.value)) {
            Validation.setFieldValidity(timeSlotInput, false, "Please choose a time slot.");
            valid = false;
        } else {
            Validation.setFieldValidity(timeSlotInput, true);
        }

        if (!Validation.isPositiveNumber(durationInput.value)) {
            Validation.setFieldValidity(durationInput, false, "Duration must be a positive number of hours.");
            valid = false;
        } else {
            Validation.setFieldValidity(durationInput, true);
        }

        if (!Validation.isNonNegativeNumber(lightingInput.value)) {
            Validation.setFieldValidity(lightingInput, false, "Lighting charges must be zero or a positive amount.");
            valid = false;
        } else {
            Validation.setFieldValidity(lightingInput, true);
        }

        return valid;
    }
});
