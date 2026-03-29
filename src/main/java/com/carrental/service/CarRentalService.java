package com.carrental.service;

import com.carrental.exception.NoAvailabilityException;
import com.carrental.model.CarType;
import com.carrental.model.Reservation;
import com.carrental.repository.InventoryRepository;

import java.time.LocalDate;

/**
 * Service layer responsible for creating reservations against an {@link InventoryRepository}.
 *
 * <p>This class performs basic request validation, constructs a {@link Reservation} instance,
 * attempts to reserve inventory by delegating to the injected {@link InventoryRepository}.
 *
 * <p>Behavior:
 * <ul>
 *     <li>Validates input parameters and throws {@link IllegalArgumentException} for invalid requests.</li>
 *     <li>Creates a {@link Reservation} object representing the requested booking period.</li>
 *     <li>Attempts to reserve inventory via {@link InventoryRepository#reserveIfAvailable} for the date
 *     range [startDate, reservation.getEndDate()). If the repository rejects the request the method
 *     fails by throwing a {@link NoAvailabilityException}.</li>
 * </ul>
 *
 * <p>Thread-safety:
 * The service itself is immutable and thread-safe provided that the injected {@link InventoryRepository}
 * implementation is thread-safe. The service does not hold any internal mutable state.
 */
public class CarRentalService {

    private final InventoryRepository inventory;

    /**
     * Creates a new CarRentalService that delegates inventory operations to the provided repository.
     *
     * @param inventory non-null InventoryRepository used to check and record reservations
     * @throws IllegalArgumentException if {@code inventory} is null
     */
    public CarRentalService(InventoryRepository inventory) {
        if (inventory == null) {
            throw new IllegalArgumentException("inventory must not be null");
        }
        this.inventory = inventory;
    }

    /**
     * Attempts to create a reservation for the specified car type and date range.
     *
     * <p>Validation performed:
     * <ul>
     *     <li>{@code type} must not be null</li>
     *     <li>{@code startDate} must not be null</li>
     *     <li>{@code days} must be a positive integer</li>
     * </ul>
     *
     * <p>On successful reservation the returned {@link Reservation} contains a generated id,
     * the requested {@link CarType}, and the computed end date (startDate + days).
     *
     * <p>Failure modes:
     * <ul>
     *     <li>Invalid arguments: throws {@link IllegalArgumentException}.</li>
     *     <li>Insufficient inventory for the requested dates: throws {@link NoAvailabilityException}.</li>
     * </ul>
     *
     * @param type the desired car type; must not be null
     * @param startDate inclusive reservation start date; must not be null
     * @param days number of days to reserve; must be greater than zero
     * @return a {@link Reservation} describing the successfully created booking
     * @throws IllegalArgumentException if any argument is invalid
     * @throws NoAvailabilityException if the inventory repository reports insufficient capacity
     */
    public Reservation reserve(CarType type, LocalDate startDate, int days) {
        if (type == null) throw new IllegalArgumentException("Car type required");
        if (startDate == null) throw new IllegalArgumentException("Start date required");
        if (days <= 0) throw new IllegalArgumentException("Days must be positive");

        Reservation reservation = new Reservation(type, startDate, days);

        boolean success = inventory.reserveIfAvailable(type, startDate, reservation.getEndDate());

        if (!success) {
            throw new NoAvailabilityException("No cars available for the selected dates");
        }

        return reservation;
    }
}