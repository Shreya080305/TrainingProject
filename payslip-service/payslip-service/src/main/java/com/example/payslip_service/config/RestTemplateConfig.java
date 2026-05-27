package com.example.payslip_service.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

/**
 * Configuration class to define the RestTemplate bean.
 */
@Configuration
public class RestTemplateConfig {

    /**
     * Declares the RestTemplate bean to enable inter-service REST calls.
     */
    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}
