package com.example.ecommerce.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.integration.annotation.MessagingGateway;
import org.springframework.integration.channel.DirectChannel;
import org.springframework.integration.config.EnableIntegration;
import org.springframework.integration.ws.SimpleWebServiceOutboundGateway;
import org.springframework.integration.http.inbound.HttpRequestHandlingMessagingGateway;
import org.springframework.integration.http.inbound.RequestMapping;
import org.springframework.http.HttpMethod;
import org.springframework.messaging.MessageChannel;
import org.springframework.integration.annotation.ServiceActivator;
import org.springframework.messaging.MessageHandler;

@Configuration
@EnableIntegration
public class IntegrationConfig {

    @Bean
    public MessageChannel soapRequests() {
        return new DirectChannel();
    }

    @Bean
    public HttpRequestHandlingMessagingGateway inboundGateway() {
        HttpRequestHandlingMessagingGateway gateway = new HttpRequestHandlingMessagingGateway(true);
        gateway.setRequestMapping(createRequestMapping());
        gateway.setRequestChannel(soapRequests());
        gateway.setReplyChannel(soapResponses());
        return gateway;
    }

    private RequestMapping createRequestMapping() {
        RequestMapping requestMapping = new RequestMapping();
        requestMapping.setPathPatterns("/services/**");
        requestMapping.setMethods(HttpMethod.POST);
        return requestMapping;
    }

    @Bean
    public MessageChannel soapResponses() {
        return new DirectChannel();
    }

    @Bean
    @ServiceActivator(inputChannel = "soapRequests")
    public MessageHandler outboundGateway() {
        SimpleWebServiceOutboundGateway gateway = new SimpleWebServiceOutboundGateway("http://localhost:8080/ws");
        gateway.setOutputChannel(soapResponses());
        return gateway;
    }

    @MessagingGateway(defaultRequestChannel = "soapRequests")
    public interface SoapGateway {
        String send(String xml);
    }
}
