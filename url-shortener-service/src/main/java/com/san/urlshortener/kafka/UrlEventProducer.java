package com.san.urlshortener.kafka;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UrlEventProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;

    private static final String TOPIC = "url-events";

    public void sendEvent(String message) {
        kafkaTemplate.send(TOPIC, message);
    }
}
