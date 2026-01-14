package com.ecommerce.inventory_service.kafka;
// Package for Kafka-related components in the inventory_service.
// This class is responsible for PRODUCING (sending) Kafka messages from inventory-service.

import lombok.RequiredArgsConstructor;
// Lombok annotation that generates a constructor with all final fields.
// Used here for constructor-based dependency injection of KafkaTemplate.

import lombok.extern.slf4j.Slf4j;
// Lombok annotation that automatically adds a 'log' field of type org.slf4j.Logger.
// You can then use log.info(), log.error(), etc. for logging.

import org.springframework.kafka.core.KafkaTemplate;
// Spring Kafka abstraction for sending messages to Kafka topics.
// KafkaTemplate<K, V> works like a helper that hides low-level producer details.[web:32]

import org.springframework.stereotype.Component;
// Marks this class as a Spring-managed bean (a component).
// Spring will detect it via component scanning and make it available for injection into other beans.

@Slf4j
// Enables a 'log' field for this class (via Lombok) for logging activities.

@Component
// Marks this class as a Spring component so it can be injected into services or consumers.

@RequiredArgsConstructor
// Lombok generates a constructor with the final field kafkaTemplate as a parameter.
// Spring will use that constructor to inject a KafkaTemplate bean.
public class InventoryEventsProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;
    // KafkaTemplate is the main object used to send messages to Kafka.
    // Here the key type is String and the value type is String:
    //  - Key: orderId (used for partitioning / ordering per order).
    //  - Value: payloadJson (the event payload as JSON string).

    public void sendReserved(String orderId, String payloadJson) {
        // This method sends an "inventory.reserved" event when inventory has been reserved successfully
        // for a particular order.

        log.info("Sending inventory.reserved for orderId={}", orderId);
        // Log an informational message so you can see in logs when this event is sent.

        kafkaTemplate.send("inventory.reserved", orderId, payloadJson);
        // Send a message to the Kafka topic named "inventory.reserved".
        // Parameters:
        //  - topic: "inventory.reserved"
        //  - key: orderId (used by Kafka to decide partition and preserve order per key)
        //  - value: payloadJson (the actual JSON content of the event)
        //
        // Spring Kafka handles creating a ProducerRecord and sending it asynchronously to Kafka.[web:32][web:73]
    }

    public void sendReservationFailed(String orderId, String payloadJson) {
        // This method sends an "inventory.reservation-failed" event when inventory reservation
        // for a given order could not be completed (e.g., not enough stock).

        log.info("Sending inventory.reservation-failed for orderId={}", orderId);
        // Log that a failure event is being sent for this orderId.

        kafkaTemplate.send("inventory.reservation-failed", orderId, payloadJson);
        // Send a message to the "inventory.reservation-failed" topic with:
        //  - key: orderId
        //  - value: payloadJson (JSON describing why reservation failed, etc.)
    }

    public void sendReleased(String orderId, String payloadJson) {
        // This method sends an "inventory.released" event when previously reserved inventory
        // is released back to available stock (for example, payment failed or order was cancelled).

        log.info("Sending inventory.released for orderId={}", orderId);
        // Log the release event with the orderId for traceability.

        kafkaTemplate.send("inventory.released", orderId, payloadJson);
        // Send a message to the "inventory.released" topic with:
        //  - key: orderId
        //  - value: payloadJson (JSON describing the release action)
    }
}
