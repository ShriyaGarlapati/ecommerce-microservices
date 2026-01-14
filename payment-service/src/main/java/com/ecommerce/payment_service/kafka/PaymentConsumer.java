// com.ecommerce.payment_service.kafka.PaymentConsumer
package com.ecommerce.payment_service.kafka;
import com.ecommerce.payment_service.kafka.dto.InventoryReservedEvent;

import com.ecommerce.payment_service.dto.PaymentRequest;
import com.ecommerce.payment_service.dto.PaymentResponse;
import com.ecommerce.payment_service.kafka.dto.InventoryReservedEvent;
import com.ecommerce.payment_service.kafka.dto.PaymentCompletedEvent;
import com.ecommerce.payment_service.kafka.dto.PaymentFailedEvent;
import com.ecommerce.payment_service.service.PaymentService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class PaymentConsumer {

    private final PaymentService paymentService;
    private final PaymentEventsProducer paymentEventsProducer;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "inventory.reserved", groupId = "payment-service-group")
    public void onInventoryReserved(String payloadJson) {
        log.info("PaymentConsumer received inventory.reserved payload={}", payloadJson);

        try {
            InventoryReservedEvent event = objectMapper.readValue(payloadJson, InventoryReservedEvent.class);

            PaymentRequest paymentRequest = PaymentRequest.builder()
                    .orderId(/* map orderNumber to orderId or store orderNumber in payment */ null)
                    .tenantId(event.getTenantId())
                    .amount(event.getTotalAmount())
                    .currency(event.getCurrency())
                    .paymentMethod("MOCK")
                    .paymentMethodData("{}")
                    .gateway("MOCK")
                    .build();

            PaymentResponse paymentResponse = paymentService.createPayment(paymentRequest);

            if ("SUCCESS".equalsIgnoreCase(paymentResponse.getStatus())) {
                PaymentCompletedEvent completedEvent = PaymentCompletedEvent.builder()
                        .orderNumber(event.getOrderNumber())
                        .tenantId(event.getTenantId())
                        .userId(event.getUserId())
                        .amount(paymentResponse.getAmount())
                        .currency(paymentResponse.getCurrency())
                        .status("PAID")
                        .build();

                String payload = objectMapper.writeValueAsString(completedEvent);
                paymentEventsProducer.sendPaymentCompleted(event.getOrderNumber(), payload);
                log.info("PaymentConsumer sent payments.completed for orderNumber={}", event.getOrderNumber());
            } else {
                PaymentFailedEvent failedEvent = PaymentFailedEvent.builder()
                        .orderNumber(event.getOrderNumber())
                        .tenantId(event.getTenantId())
                        .userId(event.getUserId())
                        .amount(paymentResponse.getAmount())
                        .currency(paymentResponse.getCurrency())
                        .reason(paymentResponse.getFailureReason())
                        .build();

                String payload = objectMapper.writeValueAsString(failedEvent);
                paymentEventsProducer.sendPaymentFailed(event.getOrderNumber(), payload);
                log.info("PaymentConsumer sent payments.failed for orderNumber={}", event.getOrderNumber());
            }

        } catch (Exception e) {
            log.error("Error processing inventory.reserved message", e);
            // Optionally send payments.failed with reason or route to DLQ
        }
    }
}
