package ru.sber.rate_printer.discovery;

import org.apache.curator.framework.CuratorFramework;
import org.apache.curator.x.discovery.ServiceDiscovery;
import org.apache.curator.x.discovery.ServiceDiscoveryBuilder;
import org.apache.curator.x.discovery.ServiceInstance;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

@Component
public class ServiceDiscoveryClient {

    private final CuratorFramework curatorFramework;
    private final String serviceName;
    private ServiceDiscovery<Void> serviceDiscovery;
    private List<ServiceInstance<Void>> instances = new ArrayList<>();
    private final AtomicInteger counter = new AtomicInteger(0);

    public ServiceDiscoveryClient(
            CuratorFramework curatorFramework,
            @Value("${spring.application.name}") String serviceName) {
        this.curatorFramework = curatorFramework;
        this.serviceName = serviceName;
    }

    @PostConstruct
    public void init() throws Exception {
        serviceDiscovery = ServiceDiscoveryBuilder.builder(Void.class)
                .client(curatorFramework)
                .basePath("/services")
                .build();
        serviceDiscovery.start();
        updateInstances();
    }

    public void updateInstances() throws Exception {
        instances = new ArrayList<>(serviceDiscovery.queryForInstances(serviceName));
    }

    public String getNextInstanceUrl() throws Exception {
        if (instances.isEmpty()) {
            updateInstances();
        }
        if (instances.isEmpty()) {
            throw new RuntimeException("No available instances of " + serviceName);
        }
        int index = counter.getAndIncrement() % instances.size();
        ServiceInstance<Void> instance = instances.get(index);
        return String.format("http://%s:%d", instance.getAddress(), instance.getPort());
    }
}