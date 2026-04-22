package ru.ris.hotelapp.notification;

import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * In-memory очередь уведомлений по userId (наполняется Kafka consumer).
 */
@Component
public class GuestNotificationStore {

    private static final int MAX_PER_USER = 100;

    private final AtomicLong idSeq = new AtomicLong(1);
    private final ConcurrentHashMap<Long, Deque<GuestNotificationDto>> byUser = new ConcurrentHashMap<>();

    public void add(long userId, String type, String message, Long orderId) {
        long id = idSeq.getAndIncrement();
        GuestNotificationDto dto = new GuestNotificationDto(id, type, message, orderId, Instant.now());
        byUser.compute(userId, (k, existing) -> {
            Deque<GuestNotificationDto> d = existing != null ? existing : new ArrayDeque<>();
            synchronized (d) {
                d.addLast(dto);
                while (d.size() > MAX_PER_USER) {
                    d.removeFirst();
                }
            }
            return d;
        });
    }

    public List<GuestNotificationDto> listAfter(long userId, long afterId) {
        Deque<GuestNotificationDto> d = byUser.get(userId);
        if (d == null) {
            return List.of();
        }
        synchronized (d) {
            List<GuestNotificationDto> out = new ArrayList<>();
            for (GuestNotificationDto n : d) {
                if (n.id() > afterId) {
                    out.add(n);
                }
            }
            return out;
        }
    }

    /**
     * Последние записи пользователя, от новых к старым (для полного списка на фронте).
     */
    public List<GuestNotificationDto> listRecent(long userId, int limit) {
        Deque<GuestNotificationDto> d = byUser.get(userId);
        if (d == null || limit <= 0) {
            return List.of();
        }
        synchronized (d) {
            List<GuestNotificationDto> out = new ArrayList<>();
            var it = d.descendingIterator();
            int n = 0;
            while (it.hasNext() && n < limit) {
                out.add(it.next());
                n++;
            }
            return out;
        }
    }

    public void clearAll(long userId) {
        byUser.remove(userId);
    }

    public void removeByIds(long userId, Set<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return;
        }
        Deque<GuestNotificationDto> d = byUser.get(userId);
        if (d == null) {
            return;
        }
        synchronized (d) {
            d.removeIf(n -> ids.contains(n.id()));
            if (d.isEmpty()) {
                byUser.remove(userId, d);
            }
        }
    }
}
