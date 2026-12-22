package com.flash.ticket.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Version;

@Entity
public class SeatInventory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String eventId;
    private String seatId;
    private String status; // AVAILABLE, RESERVED, SOLD
    private String reservedBy;

    @Version
    private Long version; // Optimistic locking to prevent race conditions

    public SeatInventory() {}

    public SeatInventory(String eventId, String seatId, String status) {
        this.eventId = eventId;
        this.seatId = seatId;
        this.status = status;
    }

    public Long getId() { return id; }
    public String getEventId() { return eventId; }
    public String getSeatId() { return seatId; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getReservedBy() { return reservedBy; }
    public void setReservedBy(String reservedBy) { this.reservedBy = reservedBy; }
}
