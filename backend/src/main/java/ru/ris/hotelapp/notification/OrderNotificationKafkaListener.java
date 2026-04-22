package ru.ris.hotelapp.notification;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class OrderNotificationKafkaListener {

    private static final Logger log = LoggerFactory.getLogger(OrderNotificationKafkaListener.class);

    private final GuestNotificationStore store;

    public OrderNotificationKafkaListener(GuestNotificationStore store) {
        this.store = store;
    }

    @KafkaListener(
            topics = "${app.kafka.topic.order-notifications}",
            groupId = "${spring.kafka.consumer.group-id}",
            containerFactory = "orderNotificationKafkaListenerContainerFactory"
    )
    public void consume(OrderNotificationEvent event) {
        if (event == null || event.userId() == null) {
            return;
        }
        try {
            store.add(event.userId(), event.type(), event.message(), event.orderId());
        } catch (Exception e) {
            log.error("Failed to persist notification from Kafka: {}", e.getMessage(), e);
        }
    }
}
