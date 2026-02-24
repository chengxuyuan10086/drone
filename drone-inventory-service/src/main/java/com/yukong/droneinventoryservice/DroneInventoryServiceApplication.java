package com.yukong.droneinventoryservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication(exclude = {SecurityAutoConfiguration.class})
@EnableDiscoveryClient
@EnableFeignClients
public class DroneInventoryServiceApplication {

    public static void main(String[] args) {
        System.setProperty("spring.application.name", "drone-inventory-service");
        SpringApplication.run(DroneInventoryServiceApplication.class, args);
    }

}