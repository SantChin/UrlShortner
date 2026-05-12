package com.san.analyticsservice.kafka;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class InstanceLogger {

    @Value("${HOSTNAME}")
    private String hostname;

    public String getHostname() {
        return hostname;
    }
}