package com.flowpay.config;

import jakarta.validation.constraints.Min;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties(prefix = "flowpay")
@Validated
public record FlowpayProperties(
        @Min(1) int maxConcurrentPerAgent
) {
}
