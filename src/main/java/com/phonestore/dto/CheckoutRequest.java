package com.phonestore.dto;

import lombok.Data;

import java.util.List;

@Data
public class CheckoutRequest {

    private String customerName;
    private String customerPhone;
    private String customerEmail;
    private String shippingAddress;
    private String paymentMethod;
    private String notes;
    private List<CheckoutItemRequest> items;
}
