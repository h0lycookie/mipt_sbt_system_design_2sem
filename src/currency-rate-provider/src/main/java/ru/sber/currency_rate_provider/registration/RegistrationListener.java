package ru.sber.currency_rate_provider.registration;

import org.apache.curator.x.discovery.ServiceDiscovery;
import org.apache.curator.x.discovery.ServiceInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class RegistrationListener {

    @Autowired
    private ServiceDiscovery<Void> serviceDiscovery;

    @Autowired
    private ServiceInstance<Void> serviceInstance;

    @EventListener(ApplicationReadyEvent.class)
    public void register() throws Exception {
        serviceDiscovery.registerService(serviceInstance);
    }
}