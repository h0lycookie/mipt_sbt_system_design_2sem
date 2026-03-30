package ru.sber.common.logging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class VersionLogger {
    private static final Logger log = LoggerFactory.getLogger(VersionLogger.class);

    @Value("${spring.application.name}")
    private String appName;

    @Value("${application.version:unknown}")
    private String appVersion;

    @EventListener(ApplicationReadyEvent.class)
    public void logVersion() {
        log.info("Application '{}' started with version: {}", appName, appVersion);
    }
}