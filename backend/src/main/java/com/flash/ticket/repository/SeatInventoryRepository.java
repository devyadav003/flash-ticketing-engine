package com.flash.ticket.repository;

import com.flash.ticket.domain.SeatInventory;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SeatInventoryRepository extends JpaRepository<SeatInventory, Long> {
    Optional<SeatInventory> findByEventIdAndSeatId(String eventId, String seatId);
}
