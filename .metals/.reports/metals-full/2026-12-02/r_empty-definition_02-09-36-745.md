error id: file:///C:/7may25_cloudbkp/Venkat%20-%20Personal/reservation-api/src/main/java/com/ticketbooking/reservation/entity/WaitlistEntry.java:
file:///C:/7may25_cloudbkp/Venkat%20-%20Personal/reservation-api/src/main/java/com/ticketbooking/reservation/entity/WaitlistEntry.java
empty definition using pc, found symbol in pc: 
empty definition using semanticdb
empty definition using fallback
non-local guesses:

offset: 412
uri: file:///C:/7may25_cloudbkp/Venkat%20-%20Personal/reservation-api/src/main/java/com/ticketbooking/reservation/entity/WaitlistEntry.java
text:
```scala

package com.ticketbooking.reservation.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "waitlist_entries")
public class WaitlistEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "seat_id", nullable = false)
    private Seat seat;

    @Column(name@@ = "customer_email", nullable = false, length = 254)
    private String customerEmail;

    @Column(nullable = false, length = 20)
    private String status = "WAITING";

    @Column(name = "created_at", insertable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", insertable = false)
    private Instant updatedAt;

    protected WaitlistEntry() {
    }

    public WaitlistEntry(Seat seat, String customerEmail) {
        this.seat = seat;
        this.customerEmail = customerEmail;
    }

    public Long getId() {
        return id;
    }

    public Seat getSeat() {
        return seat;
    }

    public String getCustomerEmail() {
        return customerEmail;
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

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}

```


#### Short summary: 

empty definition using pc, found symbol in pc: 