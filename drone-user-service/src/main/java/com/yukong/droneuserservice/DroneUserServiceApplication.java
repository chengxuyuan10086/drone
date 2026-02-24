package com.yukong.droneuserservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication(exclude = {SecurityAutoConfiguration.class})
@EnableDiscoveryClient
// 移除了@ComponentScan，因为common模块通过spring.factories自动配置
public class DroneUserServiceApplication {

    public static void main(String[] args) {
        System.setProperty("spring.application.name", "drone-user-service");
        SpringApplication.run(DroneUserServiceApplication.class, args);
    }

}