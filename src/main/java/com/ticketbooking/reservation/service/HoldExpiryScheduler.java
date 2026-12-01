package com.ticketbooking.reservation.service;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class HoldExpiryScheduler {

    private final HoldExpiryService holdExpiryService;

    public HoldExpiryScheduler(HoldExpiryService holdExpiryService) {
        this.holdExpiryService = holdExpiryService;
    }

    @Scheduled(fixedDelay = 30000)
    public void expireHoldsPeriodically() {
        int count = holdExpiryService.expireHolds();

        if (count > 0) {
            System.out.println("Expired holds: " + count);
        }
    }
}