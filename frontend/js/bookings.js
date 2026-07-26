/**
 * bookings.js
 * ------------------------------------------------------------------
 * Handles the "My Bookings" page (my-bookings.html).
 *
 * Key requirement: action buttons are NEVER hard-coded by booking type.
 * For every booking card, this file calls
 *   GET /api/bookings/{id}/valid-transitions
 * and renders exactly one button per status returned - so an invalid
 * action can never be shown to the user.
 * ------------------------------------------------------------------
 */

const STATUS_BADGE_CLASS = {
    RESERVED: "text-bg-secondary",
    PICKED_UP: "text-bg-primary",
    RETURNED_INSPECTED: "text-bg-warning",
    CLOSED: "text-bg-dark",
    CONFIRMED: "text-bg-primary",
    IN_PROGRESS: "text-bg-info",
    COMPLETED: "text-bg-success",
    CANCELLED: "text-bg-danger",
};

const TRANSITION_BUTTON = {
    PICKED_UP: { label: "Mark Picked Up", className: "btn-primary" },
    RETURNED_INSPECTED: { label: "Mark Returned & Inspected", className: "btn-warning" },
    CLOSED: { label: "Close Booking", className: "btn-dark" },
    CONFIRMED: { label: "Confirm Booking", className: "btn-primary" },
    IN_PROGRESS: { label: "Start Session", className: "btn-info" },
    COMPLETED: { label: "Mark Completed", className: "btn-success" },
    CANCELLED: { label: "Cancel Booking", className: "btn-outline-danger" },
};

let currentFilter = "ALL";

document.addEventListener("DOMContentLoaded", () => {
    loadBookings();

    document.querySelectorAll("[data-filter]").forEach((btn) => {
        btn.addEventListener("click", () => {
            document.querySelectorAll("[data-filter]").forEach((b) => b.classList.remove("active"));
            btn.classList.add("active");
            currentFilter = btn.dataset.filter;
            loadBookings();
        });
    });

    document.getElementById("refreshBookingsBtn")?.addEventListener("click", loadBookings);
});

async function loadBookings() {
    const container = document.getElementById("bookingsContainer");
    const emptyState = document.getElementById("emptyState");
    if (!container) return;

    try {
        let bookings;
        if (currentFilter === "EQUIPMENT") {
            bookings = await BookingAPI.getEquipmentBookings();
        } else if (currentFilter === "PLAYGROUND") {
            bookings = await BookingAPI.getPlaygroundBookings();
        } else {
            bookings = await BookingAPI.getAllBookings();
        }

        container.innerHTML = "";

        if (!bookings || bookings.length === 0) {
            emptyState.classList.remove("d-none");
            return;
        }
        emptyState.classList.add("d-none");

        // Fetch valid transitions for every booking in parallel, then render.
        const withTransitions = await Promise.all(
            bookings.map(async (booking) => {
                const transitions = await BookingAPI.getValidTransitions(booking.id);
                return { booking, transitions };
            })
        );

        withTransitions.forEach(({ booking, transitions }) => {
            container.insertAdjacentHTML("beforeend", renderBookingCard(booking, transitions));
        });

        attachCardEventListeners();
    } catch (err) {
        showErrorAlert(err.message || "Failed to load bookings.");
    }
}

function renderBookingCard(booking, validTransitions) {
    const badgeClass = STATUS_BADGE_CLASS[booking.status] || "text-bg-secondary";
    const typeLabel = booking.bookingType === "EQUIPMENT" ? "Equipment Rental" : "Playground Booking";
    const typeBadgeClass = booking.bookingType === "EQUIPMENT" ? "text-bg-info" : "text-bg-success";

    const detailsHtml = booking.bookingType === "EQUIPMENT"
        ? `
            <li><strong>Equipment:</strong> ${escapeHtml(booking.equipmentType)}</li>
            <li><strong>Quantity:</strong> ${booking.quantity}</li>
            <li><strong>Security Deposit:</strong> $${Number(booking.securityDeposit).toFixed(2)}</li>
            <li><strong>Expected Return:</strong> ${booking.expectedReturnDate}</li>
        `
        : `
            <li><strong>Court Type:</strong> ${escapeHtml(booking.courtType)}</li>
            <li><strong>Time Slot:</strong> ${escapeHtml(booking.timeSlot)}</li>
            <li><strong>Duration:</strong> ${booking.durationHours} hour(s)</li>
            <li><strong>Lighting Charges:</strong> $${Number(booking.lightingCharges).toFixed(2)}</li>
        `;

    const actionButtons = validTransitions.length > 0
        ? validTransitions.map((status) => {
            const config = TRANSITION_BUTTON[status] || { label: status, className: "btn-outline-secondary" };
            return `<button type="button" class="btn btn-sm ${config.className} transition-btn"
                        data-id="${booking.id}" data-status="${status}">${config.label}</button>`;
        }).join(" ")
        : `<span class="text-muted small fst-italic">No further actions available</span>`;

    return `
        <div class="col-12 col-md-6 col-lg-4 mb-4">
            <div class="card booking-card h-100 shadow-sm">
                <div class="card-header d-flex justify-content-between align-items-center">
                    <span class="badge ${typeBadgeClass}">${typeLabel}</span>
                    <span class="badge ${badgeClass}">${booking.status.replace(/_/g, " ")}</span>
                </div>
                <div class="card-body">
                    <h5 class="card-title mb-1">${escapeHtml(booking.customerName)}</h5>
                    <p class="text-muted small mb-3">${escapeHtml(booking.customerContact)}</p>
                    <ul class="list-unstyled small booking-details mb-3">
                        ${detailsHtml}
                        <li><strong>Payment Status:</strong> ${booking.paymentStatus}</li>
                        <li><strong>Booking #:</strong> ${booking.id}</li>
                    </ul>
                </div>
                <div class="card-footer bg-white border-top-0">
                    <div class="d-flex flex-wrap gap-2 mb-2">${actionButtons}</div>
                    <button type="button" class="btn btn-sm btn-outline-secondary delete-btn w-100" data-id="${booking.id}">
                        Delete Record
                    </button>
                </div>
            </div>
        </div>
    `;
}

function attachCardEventListeners() {
    document.querySelectorAll(".transition-btn").forEach((btn) => {
        btn.addEventListener("click", async () => {
            const id = btn.dataset.id;
            const status = btn.dataset.status;
            try {
                await BookingAPI.updateStatus(id, status);
                showSuccessAlert(`Booking #${id} updated to ${status.replace(/_/g, " ")}.`);
                loadBookings();
            } catch (err) {
                showErrorAlert(err.message || "Failed to update booking status.");
            }
        });
    });

    document.querySelectorAll(".delete-btn").forEach((btn) => {
        btn.addEventListener("click", async () => {
            const id = btn.dataset.id;
            if (!confirm(`Delete booking #${id}? This cannot be undone.`)) return;
            try {
                await BookingAPI.deleteBooking(id);
                showSuccessAlert(`Booking #${id} deleted.`);
                loadBookings();
            } catch (err) {
                showErrorAlert(err.message || "Failed to delete booking.");
            }
        });
    });
}

function escapeHtml(value) {
    if (value === null || value === undefined) return "";
    return String(value)
        .replace(/&/g, "&amp;")
        .replace(/</g, "&lt;")
        .replace(/>/g, "&gt;")
        .replace(/"/g, "&quot;");
}
