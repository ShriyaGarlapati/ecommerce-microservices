package com.ecommerce.order_service.config;


import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicsConfig {

    @Bean
    public NewTopic ordersCreated() {
        return TopicBuilder.name("orders.created").partitions(3).replicas(1).build();
    }

    @Bean
    public NewTopic inventoryReserved() {
        return TopicBuilder.name("inventory.reserved").partitions(3).replicas(1).build();
    }

    @Bean
    public NewTopic inventoryReservationFailed() {
        return TopicBuilder.name("inventory.reservation-failed").partitions(3).replicas(1).build();
    }

    @Bean
    public NewTopic inventoryReleased() {
        return TopicBuilder.name("inventory.released").partitions(3).replicas(1).build();
    }

    @Bean
    public NewTopic paymentsInitiated() {
        return TopicBuilder.name("payments.initiated").partitions(3).replicas(1).build();
    }

    @Bean
    public NewTopic paymentsCompleted() {
        return TopicBuilder.name("payments.completed").partitions(3).replicas(1).build();
    }

    @Bean
    public NewTopic paymentsFailed() {
        return TopicBuilder.name("payments.failed").partitions(3).replicas(1).build();
    }

    @Bean
    public NewTopic paymentsRefundInitiated() {
        return TopicBuilder.name("payments.refund-initiated").partitions(3).replicas(1).build();
    }

    @Bean
    public NewTopic paymentsRefunded() {
        return TopicBuilder.name("payments.refunded").partitions(3).replicas(1).build();
    }

    @Bean
    public NewTopic usersRegistered() {
        return TopicBuilder.name("users.registered").partitions(3).replicas(1).build();
    }

    @Bean
    public NewTopic usersPasswordResetRequested() {
        return TopicBuilder.name("users.password-reset-requested").partitions(3).replicas(1).build();
    }

    @Bean
    public NewTopic productsCreated() {
        return TopicBuilder.name("products.created").partitions(3).replicas(1).build();
    }

    @Bean
    public NewTopic productsUpdated() {
        return TopicBuilder.name("products.updated").partitions(3).replicas(1).build();
    }

    @Bean
    public NewTopic notificationsEmailRequested() {
        return TopicBuilder.name("notifications.email-requested").partitions(3).replicas(1).build();
    }

    @Bean
    public NewTopic notificationsEmailSent() {
        return TopicBuilder.name("notifications.email-sent").partitions(3).replicas(1).build();
    }

    @Bean
    public NewTopic eventsProductViewed() {
        return TopicBuilder.name("events.product-viewed").partitions(3).replicas(1).build();
    }

    @Bean
    public NewTopic eventsProductAddedToCart() {
        return TopicBuilder.name("events.product-added-to-cart").partitions(3).replicas(1).build();
    }

    @Bean
    public NewTopic eventsOrderCompleted() {
        return TopicBuilder.name("events.order-completed").partitions(3).replicas(1).build();
    }
}

