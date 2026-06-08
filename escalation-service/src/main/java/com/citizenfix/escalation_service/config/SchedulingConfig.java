package com.citizenfix.escalation_service.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

@Configuration
@EnableScheduling
public class SchedulingConfig {
    // Scheduling is configured via @EnableScheduling in main application class
    // Properties are configured in application-dev.properties
}