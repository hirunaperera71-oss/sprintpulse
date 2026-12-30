package io.sprintpulse.gateway.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GatewayRouteConfig {

    @Bean
    RouteLocator explicitAuthRouteLocator(RouteLocatorBuilder builder) {
        return builder.routes()
                .route("auth-service-explicit", r -> r.path("/api/v1/auth/**")
                        .filters(f -> f.circuitBreaker(c -> c
                                .setName("authCircuitBreaker")
                                .setFallbackUri("forward:/fallback/service")))
                        .uri("lb://AUTH-SERVICE"))
                .build();
    }
}