package com.sportsbooking.repository;

import com.sportsbooking.entity.Booking;
import com.sportsbooking.entity.EquipmentRental;
import com.sportsbooking.entity.PlaygroundBooking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Spring Data JPA repository for {@link Booking}.
 *
 * Because {@code Booking} uses SINGLE_TABLE inheritance with a discriminator column,
 * Hibernate can query the concrete subclasses ({@link EquipmentRental},
 * {@link PlaygroundBooking}) directly - JPQL queries against the subclass entity name
 * automatically restrict results to rows with the matching discriminator value, with
 * no manual filtering or {@code instanceof} checks required.
 */
@Repository
public interface TrackerRepository extends JpaRepository<Booking, Long> {

    @Query("SELECT e FROM EquipmentRental e ORDER BY e.createdAt DESC")
    List<EquipmentRental> findAllEquipmentRentals();

    @Query("SELECT p FROM PlaygroundBooking p ORDER BY p.createdAt DESC")
    List<PlaygroundBooking> findAllPlaygroundBookings();

    List<Booking> findAllByOrderByCreatedAtDesc();
}
