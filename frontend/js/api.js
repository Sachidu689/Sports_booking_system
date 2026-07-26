/**
 * api.js
 * ------------------------------------------------------------------
 * Central fetch() wrapper for every call this frontend makes to the
 * Spring Boot REST API, plus small shared UI helpers (spinner + toasts)
 * used across all pages.
 * ------------------------------------------------------------------
 */

// Change this if the backend runs on a different host/port.
const API_BASE_URL = "http://localhost:8080/api/bookings";

/**
 * Generic request helper. Wraps fetch() with async/await, JSON handling,
 * and consistent error propagation using the backend's ErrorResponseDTO shape.
 */
async function apiRequest(path, options = {}) {
    const url = `${API_BASE_URL}${path}`;
    const config = {
        headers: { "Content-Type": "application/json" },
        ...options,
    };

    try {
        showSpinner();
        const response = await fetch(url, config);

        // 204 No Content (DELETE) has no body to parse.
        if (response.status === 204) {
            return null;
        }

        const data = await response.json().catch(() => null);

        if (!response.ok) {
            const message = (data && data.message) ? data.message : `Request failed with status ${response.status}`;
            throw new Error(message);
        }

        return data;
    } finally {
        hideSpinner();
    }
}

const BookingAPI = {
    createBooking: (payload) => apiRequest("", { method: "POST", body: JSON.stringify(payload) }),

    getAllBookings: (params = {}) => {
        const query = new URLSearchParams(params).toString();
        return apiRequest(query ? `?${query}` : "");
    },

    getEquipmentBookings: () => apiRequest("/equipment"),

    getPlaygroundBookings: () => apiRequest("/playground"),

    getBookingById: (id) => apiRequest(`/${id}`),

    getValidTransitions: (id) => apiRequest(`/${id}/valid-transitions`),

    updateStatus: (id, status) =>
        apiRequest(`/${id}/status`, { method: "PATCH", body: JSON.stringify({ status }) }),

    updateBooking: (id, payload) =>
        apiRequest(`/${id}`, { method: "PUT", body: JSON.stringify(payload) }),

    deleteBooking: (id) => apiRequest(`/${id}`, { method: "DELETE" }),
};

// ------------------------------------------------------------------
// Shared UI helpers: loading spinner + toast notifications
// ------------------------------------------------------------------

let activeRequests = 0;

function showSpinner() {
    activeRequests += 1;
    const overlay = document.getElementById("loadingOverlay");
    if (overlay) overlay.classList.remove("d-none");
}

function hideSpinner() {
    activeRequests = Math.max(0, activeRequests - 1);
    if (activeRequests === 0) {
        const overlay = document.getElementById("loadingOverlay");
        if (overlay) overlay.classList.add("d-none");
    }
}

/**
 * Shows a Bootstrap toast. type: "success" | "danger" | "warning" | "info"
 */
function showToast(message, type = "success") {
    const container = document.getElementById("toastContainer");
    if (!container) {
        // Fallback so nothing silently fails if a page forgot the container.
        alert(message);
        return;
    }

    const toastId = `toast-${Date.now()}`;
    const toastHtml = `
        <div id="${toastId}" class="toast align-items-center text-bg-${type} border-0" role="alert" aria-live="assertive" aria-atomic="true">
            <div class="d-flex">
                <div class="toast-body">${message}</div>
                <button type="button" class="btn-close btn-close-white me-2 m-auto" data-bs-dismiss="toast" aria-label="Close"></button>
            </div>
        </div>`;

    container.insertAdjacentHTML("beforeend", toastHtml);
    const toastEl = document.getElementById(toastId);
    const toast = new bootstrap.Toast(toastEl, { delay: 4000 });
    toast.show();
    toastEl.addEventListener("hidden.bs.toast", () => toastEl.remove());
}

function showSuccessAlert(message) {
    showToast(message, "success");
}

function showErrorAlert(message) {
    showToast(message, "danger");
}
