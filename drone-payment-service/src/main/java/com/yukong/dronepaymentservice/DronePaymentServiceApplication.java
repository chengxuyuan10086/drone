package com.yukong.dronepaymentservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.amqp.RabbitAutoConfiguration;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication(exclude = {SecurityAutoConfiguration.class})
@EnableDiscoveryClient
public class DronePaymentServiceApplication {

    public static void main(String[] args) {
        System.setProperty("spring.application.name", "drone-payment-service");
        SpringApplication.run(DronePaymentServiceApplication.class, args);
    }

}