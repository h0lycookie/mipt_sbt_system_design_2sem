package ru.sber.currency_rate_provider.registration;

import org.apache.curator.x.discovery.ServiceDiscovery;
import org.apache.curator.x.discovery.ServiceInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.ContextClosedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class DeregistrationListener {

    @Autowired
    private ServiceDiscovery<Void> serviceDiscovery;

    @Autowired
    private ServiceInstance<Void> serviceInstance;

    @EventListener(ContextClosedEvent.class)
    public void deregister() throws Exception {
        serviceDiscovery.unregisterService(serviceInstance);
    }
}