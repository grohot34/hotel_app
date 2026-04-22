package ru.ris.hotelapp.application.service;

import com.stripe.Stripe;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.model.Event;
import com.stripe.model.checkout.Session;
import com.stripe.net.Webhook;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.ris.hotelapp.domain.exception.BusinessRuleException;
import ru.ris.hotelapp.domain.exception.EntityNotFoundException;
import ru.ris.hotelapp.domain.exception.IntegrationException;
import ru.ris.hotelapp.domain.model.OrderStatus;
import ru.ris.hotelapp.domain.model.PaymentStatus;
import ru.ris.hotelapp.infrastructure.persistence.jpa.entity.OrderEntity;
import ru.ris.hotelapp.infrastructure.persistence.jpa.entity.PaymentEntity;
import ru.ris.hotelapp.infrastructure.persistence.jpa.entity.UserEntity;
import ru.ris.hotelapp.infrastructure.persistence.jpa.repository.GuestRepository;
import ru.ris.hotelapp.infrastructure.persistence.jpa.repository.OrderRepository;
import ru.ris.hotelapp.infrastructure.persistence.jpa.repository.PaymentRepository;
import ru.ris.hotelapp.infrastructure.persistence.jpa.repository.UserRepository;
import ru.ris.hotelapp.security.EmailNormalization;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class PaymentService {

    private final OrderRepository orderRepository;
    private final OrderService orderService;
    private final PaymentRepository paymentRepository;
    private final UserRepository userRepository;
    private final GuestRepository guestRepository;

    @Value("${stripe.secret-key:}")
    private String stripeSecretKey;

    @Value("${stripe.webhook-secret:}")
    private String stripeWebhookSecret;

    @Value("${stripe.currency:byn}")
    private String stripeCurrency;

    @Value("${app.frontend-url:http://localhost:5173}")
    private String frontendUrl;

    public PaymentService(OrderRepository orderRepository,
                          OrderService orderService,
                          PaymentRepository paymentRepository,
                          UserRepository userRepository,
                          GuestRepository guestRepository) {
        this.orderRepository = orderRepository;
        this.orderService = orderService;
        this.paymentRepository = paymentRepository;
        this.userRepository = userRepository;
        this.guestRepository = guestRepository;
    }

    @PostConstruct
    void initStripe() {
        if (stripeSecretKey != null && !stripeSecretKey.isBlank()) {
            Stripe.apiKey = stripeSecretKey;
        }
    }

    @Transactional
    public String createCheckoutSession(Long orderId, String userEmail) {
        if (stripeSecretKey == null || stripeSecretKey.isBlank()) {
            throw IntegrationException.stripeNotConfigured();
        }

        String emailKey = EmailNormalization.normalize(userEmail);
        UserEntity user = userRepository.findByEmailIgnoreCase(emailKey)
                .orElseThrow(() -> EntityNotFoundException.userByEmail(userEmail));
        var guest = guestRepository.findByUser(user)
                .orElseThrow(EntityNotFoundException::guestProfileForUser);

        OrderEntity order = orderRepository.findById(orderId)
                .orElseThrow(() -> EntityNotFoundException.order(orderId));

        if (!order.getGuest().getId().equals(guest.getId())) {
            throw BusinessRuleException.orderAccessDenied();
        }
        if (order.getStatus() != OrderStatus.CREATED) {
            throw BusinessRuleException.orderOnlyCreatedPayable();
        }

        long amountMinor = toMinorUnits(order.getTotalAmount());
        String currency = stripeCurrency.toLowerCase();

        String successUrl = frontendUrl + "/payment/success?session_id={CHECKOUT_SESSION_ID}";
        String cancelUrl = frontendUrl + "/orders";

        try {
            com.stripe.param.checkout.SessionCreateParams params = com.stripe.param.checkout.SessionCreateParams.builder()
                    .setMode(com.stripe.param.checkout.SessionCreateParams.Mode.PAYMENT)
                    .addLineItem(
                            com.stripe.param.checkout.SessionCreateParams.LineItem.builder()
                                    .setQuantity(1L)
                                    .setPriceData(
                                            com.stripe.param.checkout.SessionCreateParams.LineItem.PriceData.builder()
                                                    .setCurrency(currency)
                                                    .setUnitAmount(amountMinor)
                                                    .setProductData(
                                                            com.stripe.param.checkout.SessionCreateParams.LineItem.PriceData.ProductData.builder()
                                                                    .setName("Заказ #" + orderId)
                                                                    .build())
                                                    .build())
                                    .build())
                    .setSuccessUrl(successUrl)
                    .setCancelUrl(cancelUrl)
                    .putMetadata("orderId", String.valueOf(orderId))
                    .build();

            Session session = Session.create(params);

            PaymentEntity payment = PaymentEntity.builder()
                    .order(order)
                    .stripeCheckoutSessionId(session.getId())
                    .amountMinor(amountMinor)
                    .currency(currency)
                    .status(PaymentStatus.PENDING)
                    .build();
            paymentRepository.save(payment);

            return session.getUrl();
        } catch (Exception e) {
            throw IntegrationException.stripeSessionCreationFailed(e.getMessage(), e);
        }
    }

    /**
     * Converts order total to Stripe minor units (e.g. cents). Assumes the same scale as the configured Stripe currency.
     */
    private long toMinorUnits(BigDecimal total) {
        return total.multiply(BigDecimal.valueOf(100)).setScale(0, RoundingMode.HALF_UP).longValue();
    }

    @Transactional
    public void handleStripeWebhook(String payload, String sigHeader) {
        if (stripeWebhookSecret == null || stripeWebhookSecret.isBlank()) {
            throw IntegrationException.stripeWebhookNotConfigured();
        }
        Event event;
        try {
            event = Webhook.constructEvent(payload, sigHeader, stripeWebhookSecret);
        } catch (SignatureVerificationException e) {
            throw BusinessRuleException.invalidStripeSignature(e);
        }

        if (!"checkout.session.completed".equals(event.getType())) {
            return;
        }

        Session session = (Session) event.getDataObjectDeserializer().getObject().orElse(null);
        if (session == null) {
            return;
        }

        String orderIdStr = session.getMetadata() != null ? session.getMetadata().get("orderId") : null;
        if (orderIdStr == null) {
            return;
        }

        applyPaidSessionFromStripeCheckout(session);
    }

    /**
     * Вызывается после редиректа с Success URL: Stripe не шлёт webhook на localhost/Docker без туннеля,
     * поэтому статус заказа подтягиваем по API сессии (пользователь уже авторизован).
     */
    @Transactional
    public void confirmPaidCheckoutSession(String checkoutSessionId, String userEmail) {
        if (stripeSecretKey == null || stripeSecretKey.isBlank()) {
            throw IntegrationException.stripeNotConfigured();
        }
        String emailKey = EmailNormalization.normalize(userEmail);
        UserEntity user = userRepository.findByEmailIgnoreCase(emailKey)
                .orElseThrow(() -> EntityNotFoundException.userByEmail(userEmail));
        var guest = guestRepository.findByUser(user)
                .orElseThrow(EntityNotFoundException::guestProfileForUser);

        Session session;
        try {
            session = Session.retrieve(checkoutSessionId);
        } catch (Exception e) {
            throw BusinessRuleException.stripeSessionRetrieveFailed(
                    "Не удалось получить сессию Stripe: " + e.getMessage(), e);
        }

        String payStatus = session.getPaymentStatus();
        if (payStatus == null || !"paid".equalsIgnoreCase(payStatus)) {
            throw BusinessRuleException.paymentNotConfirmed(String.valueOf(payStatus));
        }

        String orderIdStr = session.getMetadata() != null ? session.getMetadata().get("orderId") : null;
        if (orderIdStr == null || orderIdStr.isBlank()) {
            throw BusinessRuleException.stripeOrderIdMissing();
        }
        long orderId = Long.parseLong(orderIdStr.trim());

        OrderEntity order = orderRepository.findById(orderId)
                .orElseThrow(() -> EntityNotFoundException.order(orderId));
        if (!order.getGuest().getId().equals(guest.getId())) {
            throw BusinessRuleException.orderAccessDeniedRu();
        }

        applyPaidSessionFromStripeCheckout(session);
    }

    private void applyPaidSessionFromStripeCheckout(Session session) {
        String orderIdStr = session.getMetadata() != null ? session.getMetadata().get("orderId") : null;
        if (orderIdStr == null || orderIdStr.isBlank()) {
            return;
        }
        long orderId = Long.parseLong(orderIdStr.trim());

        paymentRepository.findByStripeCheckoutSessionId(session.getId()).ifPresent(payment -> {
            if (payment.getStatus() != PaymentStatus.SUCCEEDED) {
                payment.setStatus(PaymentStatus.SUCCEEDED);
                paymentRepository.save(payment);
            }
        });

        orderService.markPaid(orderId, session.getId());
    }
}
