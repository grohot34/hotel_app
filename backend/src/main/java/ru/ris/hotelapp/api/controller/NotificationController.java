package ru.ris.hotelapp.api.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ru.ris.hotelapp.api.dto.ClearNotificationsRequest;
import ru.ris.hotelapp.domain.exception.BusinessRuleException;
import ru.ris.hotelapp.notification.GuestNotificationDto;
import ru.ris.hotelapp.notification.GuestNotificationStore;
import ru.ris.hotelapp.security.HotelUserPrincipal;

import java.util.HashSet;
import java.util.List;

@RestController
@RequestMapping("/api/v1/notifications")
public class NotificationController {

    private final GuestNotificationStore store;

    public NotificationController(GuestNotificationStore store) {
        this.store = store;
    }

    /**
     * Новые уведомления после указанного id (для опроса с фронта).
     */
    @GetMapping
    public ResponseEntity<NotificationsResponse> listAfter(
            @AuthenticationPrincipal UserDetails principal,
            @RequestParam(name = "afterId", defaultValue = "0") long afterId) {
        if (!(principal instanceof HotelUserPrincipal user)) {
            return ResponseEntity.status(401).build();
        }
        List<GuestNotificationDto> items = store.listAfter(user.getId(), afterId);
        return ResponseEntity.ok(new NotificationsResponse(items));
    }

    private static final int RECENT_MAX = 100;

    @GetMapping("/recent")
    public ResponseEntity<NotificationsResponse> listRecent(
            @AuthenticationPrincipal UserDetails principal,
            @RequestParam(name = "limit", defaultValue = "50") int limit) {
        if (!(principal instanceof HotelUserPrincipal user)) {
            return ResponseEntity.status(401).build();
        }
        int cap = Math.min(Math.max(limit, 1), RECENT_MAX);
        List<GuestNotificationDto> items = store.listRecent(user.getId(), cap);
        return ResponseEntity.ok(new NotificationsResponse(items));
    }

    @PostMapping("/clear")
    public ResponseEntity<Void> clear(
            @AuthenticationPrincipal UserDetails principal,
            @RequestBody(required = false) ClearNotificationsRequest body) {
        if (!(principal instanceof HotelUserPrincipal user)) {
            return ResponseEntity.status(401).build();
        }
        if (body == null) {
            throw BusinessRuleException.notificationsClearInvalid();
        }
        if (Boolean.TRUE.equals(body.clearAll())) {
            store.clearAll(user.getId());
            return ResponseEntity.noContent().build();
        }
        if (body.ids() != null && !body.ids().isEmpty()) {
            store.removeByIds(user.getId(), new HashSet<>(body.ids()));
            return ResponseEntity.noContent().build();
        }
        throw BusinessRuleException.notificationsClearInvalid();
    }

    public record NotificationsResponse(List<GuestNotificationDto> items) {
    }
}
