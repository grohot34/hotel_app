package ru.ris.hotelapp.application.event;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import ru.ris.hotelapp.application.service.OrderEmailPushNotifier;

@Component
public class OrderCommittedNotificationListener {

    private final OrderEmailPushNotifier notifier;

    public OrderCommittedNotificationListener(OrderEmailPushNotifier notifier) {
        this.notifier = notifier;
    }

    @Async("taskExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onOrderPaid(OrderPaidCommittedEvent event) {
        notifier.notifyOrderPaid(event.orderId());
    }

    @Async("taskExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onOrderCompleted(OrderCompletedCommittedEvent event) {
        notifier.notifyOrderCompleted(event.orderId());
    }
}
