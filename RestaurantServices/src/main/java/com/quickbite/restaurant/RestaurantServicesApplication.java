package com.quickbite.restaurant;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * QuickBite Restaurant-Service entry point.
 *
 * Port: 8082
 * DB:   quickbite_restaurant (MySQL)
 * Cache: Redis (restaurant listings, geo results)
 */
@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients(basePackages = "com.quickbite.restaurant.client")
@EnableCaching
public class RestaurantServicesApplication {

    public static void main(String[] args) {
        SpringApplication.run(RestaurantServicesApplication.class, args);
    }
}