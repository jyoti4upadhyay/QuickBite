package com.quickbite.notification;

import io.github.cdimascio.dotenv.Dotenv;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

import java.nio.file.Files;
import java.nio.file.Path;

@SpringBootApplication
@EnableDiscoveryClient
@EnableCaching
@EnableFeignClients
public class NotificationServiceApplication {

    public static void main(String[] args) {
        loadEnv();
        SpringApplication.run(NotificationServiceApplication.class, args);
    }

    private static void loadEnv() {
        String userDir = System.getProperty("user.dir");

        String[] possibleDirs = {
                userDir,
                userDir + "/NotificationService",
                userDir + "\\NotificationService"
        };

        for (String dir : possibleDirs) {
            if (Files.exists(Path.of(dir, ".env"))) {
                Dotenv dotenv = Dotenv.configure()
                        .directory(dir)
                        .ignoreIfMalformed()
                        .ignoreIfMissing()
                        .load();

                dotenv.entries().forEach(entry ->
                        System.setProperty(entry.getKey(), entry.getValue())
                );

                System.out.println("Loaded .env from: " + dir);
                return;
            }
        }

        System.out.println("No .env file found.");
    }
}