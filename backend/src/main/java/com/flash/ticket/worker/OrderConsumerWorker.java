package com.flash.ticket.worker;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class OrderConsumerWorker {

    private static final Logger log = LoggerFactory.getLogger(OrderConsumerWorker.class);

    @KafkaListener(topics = "ticket-orders", groupId = "ticketing-worker-group")
    public void processOrder(String message) {
        log.info("Consumed async ticket order from Kafka: {}", message);
    }
}
