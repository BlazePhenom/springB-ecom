package com.scaler.ecommerseApp.webhook;

import com.scaler.ecommerseApp.dto.PaymentWebhookRequest;
import com.scaler.ecommerseApp.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/webhooks")
public class PaymentWebhookController {

    private final PaymentService paymentService;

    @PostMapping("/payment")
    public void handlePaymentWebhook(@RequestBody PaymentWebhookRequest request) {
        paymentService.handleWebhook(request);
    }
}

