package ru.ris.hotelapp.notification;

import org.springframework.stereotype.Service;
import ru.ris.hotelapp.infrastructure.persistence.jpa.entity.OrderEntity;

import java.time.Instant;

@Service
public class OrderNotificationPublisher {

    public static final String TYPE_ORDER_CREATED = "ORDER_CREATED";
    public static final String TYPE_ORDER_PAID = "ORDER_PAID";
    public static final String TYPE_ORDER_CANCELLED = "ORDER_CANCELLED";

    private final OrderNotificationKafkaProducer kafkaProducer;

    public OrderNotificationPublisher(OrderNotificationKafkaProducer kafkaProducer) {
        this.kafkaProducer = kafkaProducer;
    }

    public void publishForOrder(OrderEntity order, String type, String message) {
        if (order.getGuest() == null || order.getGuest().getUser() == null) {
            return;
        }
        Long userId = order.getGuest().getUser().getId();
        kafkaProducer.publish(new OrderNotificationEvent(userId, type, message, order.getId(), Instant.now()));
    }
}
