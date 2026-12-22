package com.flash.ticket.service;

import java.time.Duration;
import java.util.Map;
import java.util.UUID;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class ReservationService {

    private final StringRedisTemplate redisTemplate;
    private final KafkaTemplate<String, String> kafkaTemplate;

    public ReservationService(
            StringRedisTemplate redisTemplate,
            KafkaTemplate<String, String> kafkaTemplate) {
        this.redisTemplate = redisTemplate;
        this.kafkaTemplate = kafkaTemplate;
    }

    public Map<String, String> reserveSeat(String eventId, String seatId, String userId, String idempotencyKey) {
        String idemRedisKey = "idem:" + idempotencyKey;

        // 1. Check Idempotency Key to prevent duplicate charges on retries
        String existingOrderId = redisTemplate.opsForValue().get(idemRedisKey);
        if (existingOrderId != null) {
            return Map.of(
                    "orderId", existingOrderId,
                    "status", "ACCEPTED",
                    "seatId", seatId,
                    "idempotentReplay", "true"
            );
        }

        // 2. Acquire Redis Distributed Lock (SETNX) for 5 minutes
        String lockKey = String.format("lock:event:%s:seat:%s", eventId, seatId);
        Boolean acquired = redisTemplate.opsForValue()
                .setIfAbsent(lockKey, userId, Duration.ofMinutes(5));

        if (Boolean.FALSE.equals(acquired)) {
            throw new IllegalStateException("Seat is already locked by another buyer");
        }

        // 3. Generate Order ID, store Idempotency response, and publish to Kafka
        String orderId = UUID.randomUUID().toString();
        redisTemplate.opsForValue().set(idemRedisKey, orderId, Duration.ofHours(24));

String payload = String.format("{\"orderId\":\"%s\",\"eventId\":\"%s\",\"seatId\":\"%s\",\"userId\":\"%s\"}",
                orderId, eventId, seatId, userId);
        kafkaTemplate.send("ticket-orders", seatId, payload);

        return Map.of(
                "orderId", orderId,
                "status", "ACCEPTED",
                "seatId", seatId,
                "idempotentReplay", "false"
        );
    }
}
