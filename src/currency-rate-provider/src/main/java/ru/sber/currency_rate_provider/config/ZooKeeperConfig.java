package ru.sber.currency_rate_provider.config;

import java.net.InetAddress;

import org.apache.curator.framework.CuratorFramework;
import org.apache.curator.framework.CuratorFrameworkFactory;
import org.apache.curator.retry.ExponentialBackoffRetry;
import org.apache.curator.x.discovery.ServiceDiscovery;
import org.apache.curator.x.discovery.ServiceDiscoveryBuilder;
import org.apache.curator.x.discovery.ServiceInstance;
import org.apache.curator.x.discovery.UriSpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ZooKeeperConfig {

    @Value("${zookeeper.connection-string:localhost:2181}")
    private String zkConnectionString;

    @Value("${server.port}")
    private int serverPort;

    @Value("${spring.application.name}")
    private String serviceName;

    @Bean
    public CuratorFramework curatorFramework() {
        CuratorFramework client = CuratorFrameworkFactory.newClient(
                zkConnectionString,
                new ExponentialBackoffRetry(1000, 3)
        );
        client.start();
        return client;
    }

    @Bean
    public ServiceDiscovery<Void> serviceDiscovery(CuratorFramework curator) throws Exception {
        ServiceDiscovery<Void> discovery = ServiceDiscoveryBuilder.builder(Void.class)
                .client(curator)
                .basePath("/services")
                .build();
        discovery.start();
        return discovery;
    }

    @Bean
    public ServiceInstance<Void> serviceInstance() throws Exception {
        String address = InetAddress.getLocalHost().getHostAddress();
        return ServiceInstance.<Void>builder()
                .name(serviceName)
                .address(address)
                .port(serverPort)
                .uriSpec(new UriSpec("{scheme}://{address}:{port}"))
                .build();
    }
}
