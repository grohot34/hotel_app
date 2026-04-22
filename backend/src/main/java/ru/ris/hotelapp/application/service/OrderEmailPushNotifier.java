package ru.ris.hotelapp.application.service;

import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.ris.hotelapp.domain.model.OrderStatus;
import ru.ris.hotelapp.infrastructure.persistence.jpa.entity.OrderEntity;
import ru.ris.hotelapp.infrastructure.persistence.jpa.repository.OrderRepository;

import java.nio.charset.StandardCharsets;

@Service
public class OrderEmailPushNotifier {

    private static final Logger log = LoggerFactory.getLogger(OrderEmailPushNotifier.class);

    private final OrderRepository orderRepository;
    private final ObjectProvider<JavaMailSender> mailSenderProvider;
    private final WebPushDeliveryService webPushDeliveryService;

    @Value("${app.mail.from:}")
    private String mailFromOverride;

    @Value("${spring.mail.username:}")
    private String springMailUsername;

    public OrderEmailPushNotifier(
            OrderRepository orderRepository,
            ObjectProvider<JavaMailSender> mailSenderProvider,
            WebPushDeliveryService webPushDeliveryService) {
        this.orderRepository = orderRepository;
        this.mailSenderProvider = mailSenderProvider;
        this.webPushDeliveryService = webPushDeliveryService;
    }

    @Transactional(readOnly = true)
    public void notifyOrderPaid(long orderId) {
        orderRepository.findByIdWithGuestUserAndRoom(orderId).ifPresent(order -> {
            if (order.getStatus() != OrderStatus.PAID) {
                return;
            }
            String email = order.getGuest().getUser().getEmail();
            Long userId = order.getGuest().getUser().getId();
            String subject = "Заказ №" + order.getId() + " оплачен";
            String text = "Спасибо! Оплата заказа №" + order.getId() + " получена. Ожидайте выполнения услуг.";
            sendEmail(email, subject, text);
            webPushDeliveryService.sendToUser(userId, "Оплата принята", "Заказ №" + order.getId() + " оплачен.", "/orders");
        });
    }

    @Transactional(readOnly = true)
    public void notifyOrderCompleted(long orderId) {
        orderRepository.findByIdWithGuestUserAndRoom(orderId).ifPresent(order -> {
            if (order.getStatus() != OrderStatus.COMPLETED) {
                return;
            }
            String email = order.getGuest().getUser().getEmail();
            Long userId = order.getGuest().getUser().getId();
            String subject = "Заказ №" + order.getId() + " выполнен";
            String text = "Заказ №" + order.getId() + " отмечен как выполненный. Спасибо, что выбрали нас!";
            sendEmail(email, subject, text);
            webPushDeliveryService.sendToUser(userId, "Заказ выполнен", "Заказ №" + order.getId() + " готов.", "/orders");
        });
    }

    private void sendEmail(String to, String subject, String text) {
        JavaMailSender sender = mailSenderProvider.getIfAvailable();
        if (sender == null) {
            log.debug("Mail: JavaMailSender not configured; skip email to {}", to);
            return;
        }
        try {
            MimeMessage message = sender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, false, StandardCharsets.UTF_8.name());
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(text, false);
            helper.setFrom(resolveFromAddress());
            sender.send(message);
        } catch (Exception e) {
            log.warn("Mail: failed to send to {} — {}", to, e.getMessage());
        }
    }

    private String resolveFromAddress() {
        if (mailFromOverride != null && !mailFromOverride.isBlank()) {
            return mailFromOverride;
        }
        if (springMailUsername != null && !springMailUsername.isBlank()) {
            return springMailUsername;
        }
        return "noreply@localhost";
    }
}
