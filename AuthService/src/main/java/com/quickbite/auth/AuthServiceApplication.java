package com.quickbite.auth;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * QuickBite Auth Service entry point.
 *
 * Registers with Eureka for service discovery.
 * Scheduling enabled for cleanup jobs (expired refresh tokens).
 */
@SpringBootApplication
@EnableDiscoveryClient

@EnableScheduling
public class AuthServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(AuthServiceApplication.class, args);
    }
}