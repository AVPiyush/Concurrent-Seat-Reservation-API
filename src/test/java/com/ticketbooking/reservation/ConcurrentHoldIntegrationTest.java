
package com.ticketbooking.reservation;

import com.ticketbooking.reservation.dto.CreateHoldRequest;
import com.ticketbooking.reservation.service.HoldService;
import com.ticketbooking.reservation.repository.SeatRepository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.web.server.ResponseStatusException;

import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Testcontainers
class ConcurrentHoldIntegrationTest {

    @Container
    static final PostgreSQLContainer postgres =
            new PostgreSQLContainer("postgres:16-alpine");

    @DynamicPropertySource
    static void configureDatabase(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private HoldService holdService;

    @Autowired
    private SeatRepository seatRepository;

    @Test
    void onlyOneRequestShouldHoldASeatWhen100RequestsCompete()
            throws Exception {

        Long seatId = seatRepository.findAll()
                .stream()
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No seeded seats found"))
                .getId();

        int requestCount = 100;

        ExecutorService executor = Executors.newFixedThreadPool(requestCount);
        CountDownLatch ready = new CountDownLatch(requestCount);
        CountDownLatch start = new CountDownLatch(1);

        List<Future<Boolean>> results = new ArrayList<>();

        try {
            for (int i = 0; i < requestCount; i++) {
                final int requestNumber = i;

                results.add(executor.submit(() -> {
                    ready.countDown();
                    start.await();

                    String email = "customer" + requestNumber + "@example.com";
                    String key = "concurrent-key-" + requestNumber;

                    try {
                        holdService.createHold(
                                seatId,
                                new CreateHoldRequest(email),
                                key
                        );
                        return true;

                    } catch (ResponseStatusException ex) {
                        if (ex.getStatusCode() == HttpStatus.CONFLICT) {
                            return false;
                        }
                        throw ex;
                    }
                }));
            }

            assertTrue(ready.await(30, TimeUnit.SECONDS),
                    "Requests did not become ready in time");

            start.countDown();

            int successfulHolds = 0;

            for (Future<Boolean> result : results) {
                if (result.get(60, TimeUnit.SECONDS)) {
                    successfulHolds++;
                }
            }

            assertEquals(1, successfulHolds,
                    "Exactly one request should successfully hold the seat");

        } finally {
            start.countDown();
            executor.shutdownNow();
        }
    }
}
