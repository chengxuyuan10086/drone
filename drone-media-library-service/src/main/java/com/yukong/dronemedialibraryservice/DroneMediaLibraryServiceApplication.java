package com.yukong.dronemedialibraryservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients
public class DroneMediaLibraryServiceApplication {

    public static void main(String[] args) {
        System.setProperty("spring.application.name", "drone-media-library-service");
        SpringApplication.run(DroneMediaLibraryServiceApplication.class, args);
    }

}