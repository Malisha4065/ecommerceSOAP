package com.example.ecommerce.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.integration.annotation.MessagingGateway;
import org.springframework.integration.channel.DirectChannel;
import org.springframework.messaging.MessageChannel;

@Configuration
public class IntegrationConfig {

    @Bean
    public MessageChannel soapRequests() {
        return new DirectChannel();
    }

    @MessagingGateway(defaultRequestChannel = "soapRequests")
    public interface SoapGateway {
        String send(String xml);
    }
}
