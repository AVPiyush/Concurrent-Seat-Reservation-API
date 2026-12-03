
package com.ticketbooking.reservation.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "events")
public class Event {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(nullable = false, length = 200)
    private String venue;

    @Column(name = "starts_at", nullable = false)
    private Instant startsAt;

    @Column(name = "sales_open_at")
    private Instant salesOpenAt;

    @Column(name = "sales_close_at")
    private Instant salesCloseAt;

    @Column(nullable = false, length = 20)
    private String status = "ON_SALE";

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected Event() {
    }

    public Event(
            String name,
            String venue,
            Instant startsAt,
            Instant salesOpenAt,
            Instant salesCloseAt) {
        this.name = name;
        this.venue = venue;
        this.startsAt = startsAt;
        this.salesOpenAt = salesOpenAt;
        this.salesCloseAt = salesCloseAt;
        this.status = "ON_SALE";
        this.createdAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getVenue() {
        return venue;
    }

    public void setVenue(String venue) {
        this.venue = venue;
    }

    public Instant getStartsAt() {
        return startsAt;
    }

    public void setStartsAt(Instant startsAt) {
        this.startsAt = startsAt;
    }

    public Instant getSalesOpenAt() {
        return salesOpenAt;
    }

    public void setSalesOpenAt(Instant salesOpenAt) {
        this.salesOpenAt = salesOpenAt;
    }

    public Instant getSalesCloseAt() {
        return salesCloseAt;
    }

    public void setSalesCloseAt(Instant salesCloseAt) {
        this.salesCloseAt = salesCloseAt;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
