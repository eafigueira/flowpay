package com.flowpay;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import com.flowpay.config.FlowpayProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(FlowpayProperties.class)
public class FlowpayApplication {

    public static void main(String[] args) {
        SpringApplication.run(FlowpayApplication.class, args);
    }
}
