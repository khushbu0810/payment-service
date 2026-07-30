package com.example.payment_service.client;

import com.example.payment_service.dto.client.CustomerDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class CustomerClient {

    private final RestClient restClient;

    private static final String CUSTOMER_SERVICE = "http://localhost:8081";

    public CustomerDto getCustomer(UUID customerId) {
        return restClient.get()
                .uri(CUSTOMER_SERVICE +
                        "/api/v1/customers/" + customerId)
                .retrieve()
                .body(CustomerDto.class);
    }
}
