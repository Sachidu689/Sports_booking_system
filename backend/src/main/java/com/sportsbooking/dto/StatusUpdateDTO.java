package com.sportsbooking.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Payload for PATCH /api/bookings/{id}/status - the single field the client
 * is allowed to request a transition to.
 */
public class StatusUpdateDTO {

    @NotBlank(message = "status is required")
    private String status;

    public StatusUpdateDTO() {
    }

    public StatusUpdateDTO(String status) {
        this.status = status;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
