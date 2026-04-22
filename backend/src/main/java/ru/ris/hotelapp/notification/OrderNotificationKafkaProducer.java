package ru.ris.hotelapp.notification;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class OrderNotificationKafkaProducer {

    private static final Logger log = LoggerFactory.getLogger(OrderNotificationKafkaProducer.class);

    private final KafkaTemplate<String, OrderNotificationEvent> kafkaTemplate;

    @Value("${app.kafka.topic.order-notifications}")
    private String topic;

    public OrderNotificationKafkaProducer(KafkaTemplate<String, OrderNotificationEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publish(OrderNotificationEvent event) {
        if (event.userId() == null) {
            return;
        }
        kafkaTemplate
                .send(topic, String.valueOf(event.userId()), event)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        log.warn("Kafka send failed for user {}: {}", event.userId(), ex.getMessage());
                    }
                });
    }
}
