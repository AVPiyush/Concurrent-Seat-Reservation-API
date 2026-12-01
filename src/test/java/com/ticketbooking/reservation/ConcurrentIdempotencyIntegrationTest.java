
package com.ticketbooking.reservation;

import com.ticketbooking.reservation.dto.CreateHoldRequest;
import com.ticketbooking.reservation.dto.HoldResponse;
import com.ticketbooking.reservation.repository.SeatRepository;
import com.ticketbooking.reservation.service.HoldService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Testcontainers
class ConcurrentIdempotencyIntegrationTest {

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
    void sameIdempotencyKeyShouldReturnSameHoldForConcurrentRequests()
            throws Exception {

        Long seatId = seatRepository.findAll()
                .stream()
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No seeded seats found"))
                .getId();

        int requestCount = 10;
        String email = "same-customer@example.com";
        String idempotencyKey = "shared-concurrent-key-001";

        ExecutorService executor = Executors.newFixedThreadPool(requestCount);
        CountDownLatch ready = new CountDownLatch(requestCount);
        CountDownLatch start = new CountDownLatch(1);

        List<Future<HoldResponse>> results = new ArrayList<>();

        try {
            for (int i = 0; i < requestCount; i++) {
                results.add(executor.submit(() -> {
                    ready.countDown();
                    start.await();

                    return holdService.createHold(
                            seatId,
                            new CreateHoldRequest(email),
                            idempotencyKey
                    );
                }));
            }

            assertTrue(ready.await(30, TimeUnit.SECONDS),
                    "Requests did not become ready in time");

            start.countDown();

            List<UUID> holdIds = new ArrayList<>();

            for (Future<HoldResponse> result : results) {
                holdIds.add(result.get(60, TimeUnit.SECONDS).holdId());
            }

            UUID firstHoldId = holdIds.get(0);

            assertTrue(
                    holdIds.stream().allMatch(firstHoldId::equals),
                    "All requests should return the same hold ID"
            );

        } finally {
            start.countDown();
            executor.shutdownNow();
        }
    }
}
