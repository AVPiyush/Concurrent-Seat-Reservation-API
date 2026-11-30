package com.ticketbooking.reservation;

import com.ticketbooking.reservation.repository.SeatRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Testcontainers
class RepositoryIntegrationTest {

    @Container
    static final PostgreSQLContainer postgres =
            new PostgreSQLContainer("postgres:16-alpine")
                    .withDatabaseName("reservation_test")
                    .withUsername("test_user")
                    .withPassword("test_password");

    @DynamicPropertySource
    static void configureDatabase(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private SeatRepository seatRepository;

    @Test
    void applicationContextLoads() {
        assertThat(seatRepository).isNotNull();
    }

    @Test
    @Transactional
    void shouldFindAndLockAnExistingSeat() {
        var seats = seatRepository.findAll();

        assertThat(seats).isNotEmpty();

        Long seatId = seats.get(0).getId();

        var lockedSeat = seatRepository.findByIdForUpdate(seatId);

        assertThat(lockedSeat).isPresent();
        assertThat(lockedSeat.get().getId()).isEqualTo(seatId);
    }
}