package com.yukong.dronegatewayservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
// 移除了@ComponentScan，因为common模块通过spring.factories自动配置
public class DroneGatewayServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(DroneGatewayServiceApplication.class, args);
    }

}