package com.san.urlshortener.kafka;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class UrlEventConsumer {

    @KafkaListener(topics = "url-events", groupId = "url-group")
    public void consume(String message) {
        System.out.println("🔥 Kafka Consumed: " + message);
    }
}
