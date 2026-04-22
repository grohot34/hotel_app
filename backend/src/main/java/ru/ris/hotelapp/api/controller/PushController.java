package ru.ris.hotelapp.api.controller;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import ru.ris.hotelapp.api.dto.PushSubscribeRequest;
import ru.ris.hotelapp.api.dto.PushUnsubscribeRequest;
import ru.ris.hotelapp.api.dto.VapidPublicKeyResponse;
import ru.ris.hotelapp.application.service.PushSubscriptionService;
import ru.ris.hotelapp.application.service.WebPushDeliveryService;
import ru.ris.hotelapp.security.HotelUserPrincipal;

@RestController
@RequestMapping("/api/v1/push")
public class PushController {

    private final WebPushDeliveryService webPushDeliveryService;
    private final PushSubscriptionService pushSubscriptionService;

    @Value("${app.push.vapid.public-key:}")
    private String vapidPublicKey;

    public PushController(
            WebPushDeliveryService webPushDeliveryService,
            PushSubscriptionService pushSubscriptionService) {
        this.webPushDeliveryService = webPushDeliveryService;
        this.pushSubscriptionService = pushSubscriptionService;
    }

    @GetMapping("/vapid-public-key")
    public ResponseEntity<VapidPublicKeyResponse> vapidPublicKey() {
        if (vapidPublicKey == null || vapidPublicKey.isBlank() || !webPushDeliveryService.isEnabled()) {
            return ResponseEntity.ok(new VapidPublicKeyResponse(null));
        }
        return ResponseEntity.ok(new VapidPublicKeyResponse(vapidPublicKey.trim()));
    }

    @PostMapping("/subscriptions")
    public ResponseEntity<Void> subscribe(
            @AuthenticationPrincipal UserDetails principal,
            @Valid @RequestBody PushSubscribeRequest body) {
        if (!(principal instanceof HotelUserPrincipal user)) {
            return ResponseEntity.status(401).build();
        }
        pushSubscriptionService.subscribe(user, body);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/subscriptions")
    public ResponseEntity<Void> unsubscribe(
            @AuthenticationPrincipal UserDetails principal,
            @Valid @RequestBody PushUnsubscribeRequest body) {
        if (!(principal instanceof HotelUserPrincipal user)) {
            return ResponseEntity.status(401).build();
        }
        pushSubscriptionService.unsubscribe(user, body.endpoint());
        return ResponseEntity.noContent().build();
    }
}
