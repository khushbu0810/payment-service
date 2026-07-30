package com.example.payment_service.dto.client;

import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class MerchantDto {
    private UUID id;

    private String merchantId;

    private String businessName;

    private String status;
}
