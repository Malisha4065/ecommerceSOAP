package com.example.ecommerce.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.integration.annotation.MessagingGateway;
import org.springframework.integration.annotation.ServiceActivator;
import org.springframework.integration.annotation.Transformer;
import org.springframework.integration.channel.DirectChannel;
import org.springframework.integration.config.EnableIntegration;
import org.springframework.integration.http.inbound.HttpRequestHandlingMessagingGateway;
import org.springframework.integration.http.inbound.RequestMapping;
import org.springframework.integration.transformer.HeaderEnricher;
import org.springframework.integration.transformer.support.HeaderValueMessageProcessor;
import org.springframework.integration.transformer.support.StaticHeaderValueMessageProcessor;
import org.springframework.integration.ws.SimpleWebServiceOutboundGateway;
import org.springframework.http.HttpMethod;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessageHandler;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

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
        requestMapping.setPathPatterns("/ws");
        requestMapping.setMethods(HttpMethod.POST);
        return requestMapping;
    }

    @Bean
    public MessageChannel soapResponses() {
        return new DirectChannel();
    }

    @Bean
    @Transformer(inputChannel = "soapRequests", outputChannel = "soapRequestsWithHeader")
    public HeaderEnricher soapHeaderEnricher() {
        Map<String, HeaderValueMessageProcessor<?>> headersToAdd = new HashMap<>();
        headersToAdd.put("SOAPAction", new StaticHeaderValueMessageProcessor<>(""));
        return new HeaderEnricher(headersToAdd);
    }

    @Bean
    public MessageChannel soapRequestsWithHeader() {
        return new DirectChannel();
    }


    @Bean
    @ServiceActivator(inputChannel = "soapRequestsWithHeader")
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
