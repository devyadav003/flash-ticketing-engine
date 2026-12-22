package com.flash.ticket.controller;

import com.flash.ticket.service.ReservationService;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/reservations")
@CrossOrigin(origins = "*")
public class ReservationController {

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @PostMapping
    public ResponseEntity<Map<String, String>> createReservation(
            @RequestHeader(value = "Idempotency-Key") String idempotencyKey,
            @RequestBody Map<String, String> request) {
        try {
            Map<String, String> result = reservationService.reserveSeat(
                    request.get("eventId"),
                    request.get("seatId"),
                    request.get("userId"),
                    idempotencyKey
            );
            return ResponseEntity.status(HttpStatus.ACCEPTED).body(result);
        } catch (IllegalStateException ex) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", ex.getMessage()));
        }
    }
}
