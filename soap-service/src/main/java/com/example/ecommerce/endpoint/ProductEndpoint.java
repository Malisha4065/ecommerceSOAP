package com.example.ecommerce.endpoint;

import org.springframework.ws.server.endpoint.annotation.Endpoint;
import org.springframework.ws.server.endpoint.annotation.PayloadRoot;
import org.springframework.ws.server.endpoint.annotation.RequestPayload;
import org.springframework.ws.server.endpoint.annotation.ResponsePayload;
import com.example.ecommerce.products.GetProductRequest;
import com.example.ecommerce.products.GetProductResponse;

@Endpoint
public class ProductEndpoint {

    private static final String NAMESPACE_URI = "http://example.com/ecommerce/products";

    @PayloadRoot(namespace = NAMESPACE_URI, localPart = "GetProductRequest")
    @ResponsePayload
    public GetProductResponse getProduct(@RequestPayload GetProductRequest request) {
        GetProductResponse response = new GetProductResponse();
        response.setId(request.getId());
        response.setName("Sample Product " + request.getId());
        response.setPrice(new java.math.BigDecimal("99.99"));
        return response;
    }
}
