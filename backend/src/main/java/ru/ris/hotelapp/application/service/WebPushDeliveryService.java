package ru.ris.hotelapp.application.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import nl.martijndwars.webpush.Notification;
import nl.martijndwars.webpush.PushService;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import ru.ris.hotelapp.infrastructure.persistence.jpa.entity.PushSubscriptionEntity;
import ru.ris.hotelapp.infrastructure.persistence.jpa.repository.PushSubscriptionRepository;

import jakarta.annotation.PostConstruct;
import java.security.GeneralSecurityException;
import java.security.Security;
import java.util.List;
import java.util.Map;

@Service
public class WebPushDeliveryService {

    private static final Logger log = LoggerFactory.getLogger(WebPushDeliveryService.class);

    private final PushSubscriptionRepository pushSubscriptionRepository;
    private final ObjectMapper objectMapper;

    @Value("${app.push.vapid.public-key:}")
    private String vapidPublicKey;

    @Value("${app.push.vapid.private-key:}")
    private String vapidPrivateKey;

    @Value("${app.push.vapid.subject:mailto:noreply@localhost}")
    private String vapidSubject;

    private PushService pushService;

    public WebPushDeliveryService(
            PushSubscriptionRepository pushSubscriptionRepository,
            ObjectMapper objectMapper) {
        this.pushSubscriptionRepository = pushSubscriptionRepository;
        this.objectMapper = objectMapper;
    }

    @PostConstruct
    void initVapid() {
        if (vapidPublicKey == null || vapidPrivateKey == null
                || vapidPublicKey.isBlank() || vapidPrivateKey.isBlank()) {
            log.info("Web Push: VAPID keys not set; push delivery disabled.");
            return;
        }
        if (Security.getProvider(BouncyCastleProvider.PROVIDER_NAME) == null) {
            Security.addProvider(new BouncyCastleProvider());
        }
        try {
            pushService = new PushService(vapidPublicKey, vapidPrivateKey, vapidSubject);
        } catch (GeneralSecurityException e) {
            log.warn("Web Push: invalid VAPID keys — {}", e.getMessage());
        }
    }

    public boolean isEnabled() {
        return pushService != null;
    }

    public void sendToUser(Long userId, String title, String body, String relativeUrl) {
        if (pushService == null) {
            return;
        }
        List<PushSubscriptionEntity> subs = pushSubscriptionRepository.findByUser_Id(userId);
        if (subs.isEmpty()) {
            return;
        }
        String payload;
        try {
            payload = objectMapper.writeValueAsString(
                    Map.of("title", title, "body", body, "url", relativeUrl == null ? "/" : relativeUrl));
        } catch (JsonProcessingException e) {
            log.warn("Web Push: cannot serialize payload: {}", e.getMessage());
            return;
        }
        for (PushSubscriptionEntity sub : subs) {
            try {
                Notification notification = new Notification(
                        sub.getEndpoint(),
                        sub.getP256dhKey(),
                        sub.getAuthSecret(),
                        payload);
                pushService.send(notification);
            } catch (Exception e) {
                log.debug("Web Push: failed for endpoint {} — {}", sub.getEndpoint(), e.getMessage());
            }
        }
    }
}
