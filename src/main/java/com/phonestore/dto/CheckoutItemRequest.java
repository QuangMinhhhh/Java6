package com.phonestore.dto;

import lombok.Data;

@Data
public class CheckoutItemRequest {

    private Long phoneId;
    private Integer quantity;
}
