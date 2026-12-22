package com.flash.ticket.unit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.flash.ticket.service.ReservationService;
import java.time.Duration;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.kafka.core.KafkaTemplate;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    @Mock private StringRedisTemplate redisTemplate;
    @Mock private ValueOperations<String, String> valueOps;
    @Mock private KafkaTemplate<String, String> kafkaTemplate;
    @InjectMocks private ReservationService reservationService;

    @Test
    void reserveSeat_WhenLockContended_ThrowsConflictException() {
        when(redisTemplate.opsForValue()).thenReturn(valueOps);
        when(valueOps.get("idem:idem-key-123")).thenReturn(null);
        when(valueOps.setIfAbsent(eq("lock:event:1:seat:A1"), eq("user-1"), any(Duration.class)))
                .thenReturn(false);

        assertThrows(IllegalStateException.class, () ->
                reservationService.reserveSeat("1", "A1", "user-1", "idem-key-123"));

        verifyNoInteractions(kafkaTemplate);
    }

    @Test
    void reserveSeat_WhenLockAcquired_PublishesToKafka() {
        when(redisTemplate.opsForValue()).thenReturn(valueOps);
        when(valueOps.get("idem:idem-key-456")).thenReturn(null);
        when(valueOps.setIfAbsent(eq("lock:event:1:seat:A2"), eq("user-2"), any(Duration.class)))
                .thenReturn(true);

        Map<String, String> res = reservationService.reserveSeat("1", "A2", "user-2", "idem-key-456");

        assertEquals("ACCEPTED", res.get("status"));
        assertEquals("false", res.get("idempotentReplay"));
        verify(kafkaTemplate, times(1)).send(eq("ticket-orders"), eq("A2"), anyString());
    }

    @Test
    void reserveSeat_WhenIdempotencyKeyExists_ReturnsCachedOrderWithoutLocking() {
        when(redisTemplate.opsForValue()).thenReturn(valueOps);
        when(valueOps.get("idem:idem-repeat")).thenReturn("order-999");

        Map<String, String> res = reservationService.reserveSeat("1", "A2", "user-2", "idem-repeat");

        assertEquals("order-999", res.get("orderId"));
        assertEquals("true", res.get("idempotentReplay"));
        verifyNoInteractions(kafkaTemplate);
    }
}
