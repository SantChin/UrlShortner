package com.san.analyticsservice.kafka;

import java.net.InetAddress;
import java.net.UnknownHostException;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class UrlEventConsumer {

	 private final InstanceLogger instanceLogger;

	    public UrlEventConsumer(InstanceLogger instanceLogger) {
	        this.instanceLogger = instanceLogger;
	    }

	    @KafkaListener(topics = "url-events", groupId = "analytics-group")
	    public void consume(String message) {

	        log.info("=======================================");
	        log.info("INSTANCE : {}", instanceLogger.getHostname());
	        log.info("MESSAGE  : {}", message);
	        log.info("THREAD   : {}", Thread.currentThread().getName());
	        log.info("=======================================");
	        
	        try {
				System.out.println(
				        "Consumed by: " +
				        InetAddress.getLocalHost().getHostName()
				        + " -> " + message
				    );
			} catch (UnknownHostException e) {
				System.out.println("UnknownHostException"+e);
			}
	        
	    }
}