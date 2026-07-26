package com.sportsbooking;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point of the Sports Equipment Rental & Playground Booking System.
 *
 * This Spring Boot application exposes a REST API backed by MySQL (via Spring Data JPA)
 * that manages two kinds of bookings - Equipment Rentals and Playground Bookings - which
 * are modeled as polymorphic subclasses of the abstract {@link com.sportsbooking.entity.Booking}
 * entity using JPA Single Table Inheritance.
 */
@SpringBootApplication
public class SportsBookingApplication {

    public static void main(String[] args) {
        SpringApplication.run(SportsBookingApplication.class, args);
    }
}
