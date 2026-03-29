package com.carrental.repository;

import com.carrental.model.CarType;

import java.time.LocalDate;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;

/**
 * In-memory inventory repository for car reservations.
 *
 * <p>Reservations are tracked as booked counts per {@link CarType} and date.
 *
 * <p>Thread safety:
 * all access to booking state for a given {@link CarType} is guarded by a dedicated
 * {@link ReentrantLock}. This prevents overbooking for the same car type while allowing
 * concurrent reservations for different car types.
 */
public class InventoryRepository {

    private final Map<CarType, Integer> capacity;
    private final Map<CarType, Map<LocalDate, Integer>> bookings = new EnumMap<>(CarType.class);
    private final Map<CarType, ReentrantLock> locks = new EnumMap<>(CarType.class);

    /**
     * Creates a repository with explicit capacity per car type.
     *
     * @param capacity non-null, non-empty map containing a positive capacity for every {@link CarType}
     * @throws IllegalArgumentException if capacity is null, empty, missing a car type, or contains non-positive values
     */
    public InventoryRepository(Map<CarType, Integer> capacity) {
        validateCapacity(capacity);

        this.capacity = Collections.unmodifiableMap(new EnumMap<>(capacity));

        for (CarType type : CarType.values()) {
            bookings.put(type, new HashMap<>());
            locks.put(type, new ReentrantLock());
        }
    }

    /**
     * Creates a repository with default capacities.
     */
    public InventoryRepository() {
        this(defaultCapacity());
    }

    /**
     * Attempts to reserve one car of the given type for the date range [start, end).
     *
     * @param type  non-null car type
     * @param start inclusive start date
     * @param end   exclusive end date; must be after start
     * @return true if reservation succeeded; false if capacity is exhausted for any day in the range
     * @throws IllegalArgumentException if arguments are invalid
     */
    public boolean reserveIfAvailable(CarType type, LocalDate start, LocalDate end) {
        validateReservationInput(type, start, end);

        ReentrantLock lock = locks.get(type);
        lock.lock();
        try {
            Map<LocalDate, Integer> calendar = bookings.get(type);
            int maxCapacity = capacity.get(type);

            for (LocalDate date = start; date.isBefore(end); date = date.plusDays(1)) {
                int booked = calendar.getOrDefault(date, 0);
                if (booked >= maxCapacity) {
                    return false;
                }
            }

            for (LocalDate date = start; date.isBefore(end); date = date.plusDays(1)) {
                calendar.put(date, calendar.getOrDefault(date, 0) + 1);
            }

            return true;
        } finally {
            lock.unlock();
        }
    }

    private static void validateReservationInput(CarType type, LocalDate start, LocalDate end) {
        if (type == null) {
            throw new IllegalArgumentException("Car type must not be null");
        }
        if (start == null) {
            throw new IllegalArgumentException("Start date must not be null");
        }
        if (end == null) {
            throw new IllegalArgumentException("End date must not be null");
        }
        if (!start.isBefore(end)) {
            throw new IllegalArgumentException("Start date must be before end date");
        }
    }

    private static void validateCapacity(Map<CarType, Integer> capacity) {
        if (capacity == null || capacity.isEmpty()) {
            throw new IllegalArgumentException("Capacity must not be null or empty");
        }

        for (CarType type : CarType.values()) {
            Integer value = capacity.get(type);
            if (value == null) {
                throw new IllegalArgumentException("Capacity must contain a value for " + type);
            }
            if (value <= 0) {
                throw new IllegalArgumentException("Capacity for " + type + " must be positive");
            }
        }
    }

    private static Map<CarType, Integer> defaultCapacity() {
        Map<CarType, Integer> defaults = new EnumMap<>(CarType.class);
        defaults.put(CarType.SEDAN, 2);
        defaults.put(CarType.SUV, 2);
        defaults.put(CarType.VAN, 1);
        return defaults;
    }
}