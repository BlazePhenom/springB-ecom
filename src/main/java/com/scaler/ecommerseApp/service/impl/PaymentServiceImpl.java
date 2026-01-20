package com.scaler.ecommerseApp.service.impl;

import com.scaler.ecommerseApp.dto.PaymentRequest;
import com.scaler.ecommerseApp.dto.PaymentWebhookRequest;
import com.scaler.ecommerseApp.model.Order;
import com.scaler.ecommerseApp.model.Payment;
import com.scaler.ecommerseApp.repository.OrderRepository;
import com.scaler.ecommerseApp.repository.PaymentRepository;
import com.scaler.ecommerseApp.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private static final Logger log = LoggerFactory.getLogger(PaymentServiceImpl.class);

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;
    private final WebClient webClient;

    @Override
    public Payment createPayment(PaymentRequest request) {
        Order order = orderRepository.findById(request.getOrderId())
                .orElseThrow(() -> new IllegalArgumentException("Order not found"));

        if (!"CREATED".equals(order.getStatus())) {
            throw new IllegalStateException("Order is not in CREATED state");
        }

        Payment payment = Payment.builder()
                .orderId(order.getId())
                .amount(request.getAmount())
                .status("PENDING")
                .paymentId("pay_mock_" + UUID.randomUUID())
                .createdAt(Instant.now())
                .build();

        payment = paymentRepository.save(payment);

        // simulate async callback after 3 seconds
        triggerMockGatewayCallback(payment);

        return payment;
    }

    @Async
    protected void triggerMockGatewayCallback(Payment payment) {
        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return;
        }

        PaymentWebhookRequest webhookRequest = new PaymentWebhookRequest(
                payment.getOrderId(),
                payment.getPaymentId(),
                "SUCCESS"
        );

        log.info("Triggering mock payment webhook for order {}", payment.getOrderId());

        webClient.post()
                .uri("/api/webhooks/payment")
                .bodyValue(webhookRequest)
                .retrieve()
                .toBodilessEntity()
                .doOnError(err -> log.error("Error calling webhook", err))
                .subscribe();
    }

    @Override
    public void handleWebhook(PaymentWebhookRequest request) {
        Payment payment = paymentRepository.findByOrderId(request.getOrderId())
                .orElseThrow(() -> new IllegalArgumentException("Payment not found for order"));

        payment.setStatus(request.getStatus());
        paymentRepository.save(payment);

        Order order = orderRepository.findById(request.getOrderId())
                .orElseThrow(() -> new IllegalArgumentException("Order not found"));

        if ("SUCCESS".equalsIgnoreCase(request.getStatus())) {
            order.setStatus("PAID");
        } else {
            order.setStatus("FAILED");
        }

        orderRepository.save(order);
    }
}

