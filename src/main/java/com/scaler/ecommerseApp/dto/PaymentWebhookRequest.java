package com.scaler.ecommerseApp.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentWebhookRequest {

    private Long orderId;
    private String paymentId;
    private String status; // SUCCESS or FAILED
}

