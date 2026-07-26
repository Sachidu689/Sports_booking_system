package com.sportsbooking.util;

/**
 * Shared, immutable constants used across the application layers.
 */
public final class AppConstants {

    public static final String API_BASE_PATH = "/api/bookings";
    public static final String DATE_FORMAT_PATTERN = "yyyy-MM-dd";
    public static final String DATE_TIME_FORMAT_PATTERN = "yyyy-MM-dd'T'HH:mm:ss";

    private AppConstants() {
        // Prevents instantiation of this constants-only holder class.
    }
}
