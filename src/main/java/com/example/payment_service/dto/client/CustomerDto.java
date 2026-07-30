package com.example.payment_service.dto.client;


import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class CustomerDto {

    private UUID id;

    private String firstName;

    private String lastName;

    private String email;

    private String status;

}
