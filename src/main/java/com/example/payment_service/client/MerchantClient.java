package com.example.payment_service.client;

import com.example.payment_service.dto.client.MerchantDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class MerchantClient {

    private final RestClient restClient;

    private static final String MERCHANT_SERVICE = "http://localhost:8082";

    public MerchantDto getMerchant(UUID merchantId) {
        return restClient.get()
                .uri(MERCHANT_SERVICE +
                        "/api/v1/merchants/" + merchantId)
                .retrieve()
                .body(MerchantDto.class);
    }
}
