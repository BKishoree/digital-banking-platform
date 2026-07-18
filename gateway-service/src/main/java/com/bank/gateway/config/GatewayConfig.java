package com.bank.gateway.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GatewayConfig {

    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        return builder.routes()
                .route("account-service", r -> r
                        .path("/graphql/account/**")
                        .filters(f -> f
                                .addRequestHeader("X-Source", "gateway")
                                .circuitBreaker(config -> config
                                        .setName("accountService")
                                        .setFallbackUri("forward:/fallback/account")))
                        .uri("lb://account-service"))

                .route("payment-service", r -> r
                        .path("/api/payments/**")
                        .filters(f -> f
                                .retry(config -> config.setRetries(3))
                                .circuitBreaker(config -> config
                                        .setName("paymentService")
                                        .setFallbackUri("forward:/fallback/payment")))
                        .uri("lb://payment-service"))

                .route("notification-ws", r -> r
                        .path("/ws/notifications/**")
                        .uri("lb:ws://notification-service"))

                .build();
    }
}
