package com.carrental;

import com.carrental.exception.NoAvailabilityException;
import com.carrental.model.CarType;
import com.carrental.model.Reservation;
import com.carrental.repository.InventoryRepository;
import com.carrental.service.CarRentalService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Map;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;


public class CarRentalServiceTest {

    private InventoryRepository repository;
    private CarRentalService service;

    private static final Map<CarType, Integer> TEST_CAPACITY =
    Map.of(CarType.VAN, 1, CarType.SEDAN, 2, CarType.SUV, 2);

    @BeforeEach
    void setUp() {
        repository = new InventoryRepository(TEST_CAPACITY);
        service = new CarRentalService(repository);
    }

    @Test
    void testSingleReservationSuccess() {
        Reservation r = service.reserve(CarType.SEDAN, LocalDate.now().plusDays(1), 2);
        assertNotNull(r.getId());
        assertEquals(CarType.SEDAN, r.getCarType());
    }

    @Test
    void testOverbookingFails() {
        service.reserve(CarType.VAN, LocalDate.now().plusDays(1), 2);
        assertThrows(NoAvailabilityException.class, () -> service.reserve(CarType.VAN, LocalDate.now().plusDays(1), 2));
    }

    @Test
    void testInvalidDaysFails() {
        assertThrows(IllegalArgumentException.class,
                () -> service.reserve(CarType.SEDAN, LocalDate.now().plusDays(1), 0));
    }

    @Test
    void testConcurrentReservations() throws InterruptedException {
        int threads = 5;
        ExecutorService executor = Executors.newFixedThreadPool(threads);
        CountDownLatch latch = new CountDownLatch(threads);
        ConcurrentLinkedQueue<Boolean> results = new ConcurrentLinkedQueue<>();

        try {
            for (int i = 0; i < threads; i++) {
                executor.submit(() -> {
                    try {
                        service.reserve(CarType.VAN, LocalDate.now().plusDays(1), 2);
                        results.add(true);
                    } catch (NoAvailabilityException e) {
                        results.add(false);
                    } finally {
                        latch.countDown();
                    }
                });
            }

            latch.await();
            long successCount = results.stream().filter(Boolean::booleanValue).count();
            long failureCount = results.size() - successCount;

            assertEquals(1, successCount);
            assertEquals(4, failureCount);
        } finally {
            executor.shutdown();
        }
    }
}