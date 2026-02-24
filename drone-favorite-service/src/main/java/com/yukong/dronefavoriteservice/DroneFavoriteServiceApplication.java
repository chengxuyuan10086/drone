package com.yukong.dronefavoriteservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication(exclude = {SecurityAutoConfiguration.class})
@EnableDiscoveryClient
@EnableFeignClients
// 移除了@ComponentScan，因为common模块通过spring.factories自动配置
public class DroneFavoriteServiceApplication {

    public static void main(String[] args) {
        System.setProperty("spring.application.name", "drone-favorite-service");
        SpringApplication.run(DroneFavoriteServiceApplication.class, args);
    }

}