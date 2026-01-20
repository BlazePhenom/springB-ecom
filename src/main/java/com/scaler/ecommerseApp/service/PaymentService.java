package com.scaler.ecommerseApp.service;

import com.scaler.ecommerseApp.dto.PaymentRequest;
import com.scaler.ecommerseApp.dto.PaymentWebhookRequest;
import com.scaler.ecommerseApp.model.Payment;

public interface PaymentService {

    Payment createPayment(PaymentRequest request);

    void handleWebhook(PaymentWebhookRequest request);
}

