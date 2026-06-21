package com.springcloud.msvc.itemsn;

import java.time.Duration;

import org.springframework.cloud.circuitbreaker.resilience4j.Resilience4JCircuitBreakerFactory;
import org.springframework.cloud.circuitbreaker.resilience4j.Resilience4JConfigBuilder;
import org.springframework.cloud.client.circuitbreaker.Customizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.timelimiter.TimeLimiterConfig;

@Configuration
public class AppConfig {

        @Bean
        Customizer<Resilience4JCircuitBreakerFactory> customizerCircuitBreaker() {
                return factory -> factory
                                .configureDefault(
                                                id -> new Resilience4JConfigBuilder(id)
                                                                .circuitBreakerConfig(CircuitBreakerConfig
                                                                                .custom()
                                                                                .slidingWindowSize(10)
                                                                                .failureRateThreshold(50)
                                                                                .waitDurationInOpenState(
                                                                                                Duration.ofSeconds(10))
                                                                                .permittedNumberOfCallsInHalfOpenState(
                                                                                                5)
                                                                                .slowCallDurationThreshold(
                                                                                                Duration.ofSeconds(4))
                                                                                .slowCallRateThreshold(50)
                                                                                .build())
                                                                .timeLimiterConfig(TimeLimiterConfig
                                                                                .custom()
                                                                                .timeoutDuration(Duration.ofSeconds(4))
                                                                                .build())
                                                                .build());

        }

}
