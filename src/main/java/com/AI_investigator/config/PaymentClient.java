package com.AI_investigator.config;

import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.web.client.RestClient;

import java.util.List;
@Configuration
public class PaymentClient {

    private final DiscoveryClient discoveryClient;
    private final RestClient restClient;

    public PaymentClient(DiscoveryClient discoveryClient, RestClient.Builder restClientBuilder) {
        this.discoveryClient = discoveryClient;
        restClient = restClientBuilder.build();
    }

    @Bean("PaymentServiceInstance")
    @Lazy
    public ServiceInstance getBackendServiceInstance() {

        List<ServiceInstance> instances =
                discoveryClient.getInstances("paymentService");

        if (instances.isEmpty()) {
            throw new IllegalStateException(
                    "No instances of 'demo' service found in Eureka"
            );
        }

        return instances.get(0);
    }

    @Bean
    public RestClient getRestClient() {
        return restClient;
    }
}