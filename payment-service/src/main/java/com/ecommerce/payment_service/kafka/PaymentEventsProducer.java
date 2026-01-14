package com.ecommerce.payment_service.kafka;
// Package for Kafka-related components in payment_service.
// This class is responsible for PRODUCING (sending) Kafka messages about payments.

import lombok.RequiredArgsConstructor;
// Lombok: generates a constructor with parameters for all final fields.
// Spring will use that constructor to inject KafkaTemplate.

import lombok.extern.slf4j.Slf4j;
// Lombok: adds a static 'log' field (org.slf4j.Logger) so you can call log.info(), log.error(), etc.

import org.springframework.kafka.core.KafkaTemplate;
// Spring Kafka helper class to send messages to Kafka topics.
// KafkaTemplate<K, V> wraps the low-level KafkaProducer API.[web:85]

import org.springframework.stereotype.Component;
// Marks this class as a Spring-managed bean (component) so it can be injected into services.


@Slf4j
// Enables logging via 'log' variable.

@Component
// Registers this class as a Spring bean so it gets created and managed by the container.

@RequiredArgsConstructor
// Lombok: generates a constructor with KafkaTemplate<String, String> parameter.
// That is how Spring injects the kafkaTemplate bean.
public class PaymentEventsProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;
    // KafkaTemplate used to send messages to Kafka.
    // Key type: String (here you use orderId as key).
    // Value type: String (here you use JSON strings as payloads).

    public void sendPaymentCompleted(String orderId, String payloadJson) {
        // Send an event indicating payment completed successfully for a given order.

        log.info("Sending payments.completed for orderId={}", orderId);
        // Log that a payments.completed event is being sent, helpful for debugging and tracing.

        kafkaTemplate.send("payments.completed", orderId, payloadJson);
        // Send a message to Kafka:
        //  - Topic: "payments.completed"
        //  - Key: orderId (so all events for the same order go to the same partition -> ordered).[web:91]
        //  - Value: payloadJson (JSON with details like status, amount, etc.)
        //
        // Spring Kafka handles creating the ProducerRecord and sending it asynchronously.[web:85]
    }

    public void sendPaymentFailed(String orderId, String payloadJson) {
        // Send an event indicating payment failed for a given order.

        log.info("Sending payments.failed for orderId={}", orderId);
        // Log that a payments.failed event is being sent.

        kafkaTemplate.send("payments.failed", orderId, payloadJson);
        // Send a message to Kafka:
        //  - Topic: "payments.failed"
        //  - Key: orderId
        //  - Value: payloadJson (JSON with failure reason, code, etc.)
    }
}
