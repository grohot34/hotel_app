package ru.ris.hotelapp.application.service;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.ris.hotelapp.application.event.OrderPaidCommittedEvent;
import ru.ris.hotelapp.api.dto.CreateOrderRequest;
import ru.ris.hotelapp.domain.exception.BusinessRuleException;
import ru.ris.hotelapp.domain.exception.EntityNotFoundException;
import ru.ris.hotelapp.domain.model.OrderStatus;
import ru.ris.hotelapp.infrastructure.persistence.jpa.entity.*;
import ru.ris.hotelapp.infrastructure.persistence.jpa.repository.*;
import ru.ris.hotelapp.notification.OrderNotificationPublisher;

import java.math.BigDecimal;
import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final ServiceRepository serviceRepository;
    private final GuestRepository guestRepository;
    private final OrderNotificationPublisher notificationPublisher;
    private final ApplicationEventPublisher applicationEventPublisher;

    public OrderService(OrderRepository orderRepository,
                        ServiceRepository serviceRepository,
                        GuestRepository guestRepository,
                        OrderNotificationPublisher notificationPublisher,
                        ApplicationEventPublisher applicationEventPublisher) {
        this.orderRepository = orderRepository;
        this.serviceRepository = serviceRepository;
        this.guestRepository = guestRepository;
        this.notificationPublisher = notificationPublisher;
        this.applicationEventPublisher = applicationEventPublisher;
    }

    @Transactional
    public OrderEntity createOrder(CreateOrderRequest request, long actingUserId) {
        GuestEntity guest = guestRepository.findById(request.guestId())
                .orElseThrow(() -> EntityNotFoundException.guest(request.guestId()));
        assertGuestOwnedByUser(guest, actingUserId);
        RoomEntity room = guest.getRoom();
        if (room == null) {
            throw BusinessRuleException.roomRequiredForOrder();
        }

        OrderEntity order = new OrderEntity();
        order.setGuest(guest);
        order.setRoom(room);
        order.setStatus(OrderStatus.CREATED);

        BigDecimal total = BigDecimal.ZERO;

        for (CreateOrderRequest.Item itemReq : request.items()) {
            ServiceEntity service = serviceRepository.findById(itemReq.serviceId())
                    .orElseThrow(() -> EntityNotFoundException.service(itemReq.serviceId()));
            BigDecimal unitPrice = service.getBasePrice();
            BigDecimal itemTotal = unitPrice.multiply(BigDecimal.valueOf(itemReq.quantity()));

            OrderItemEntity item = OrderItemEntity.builder()
                    .service(service)
                    .quantity(itemReq.quantity())
                    .unitPrice(unitPrice)
                    .totalPrice(itemTotal)
                    .build();
            order.addItem(item);
            total = total.add(itemTotal);
        }

        order.setTotalAmount(total);
        order.setScheduledFor(request.scheduledFor());

        OrderEntity saved = orderRepository.save(order);
        notificationPublisher.publishForOrder(
                saved,
                OrderNotificationPublisher.TYPE_ORDER_CREATED,
                "Заказ №" + saved.getId() + " создан. Оформите оплату.");
        return saved;
    }

    @Transactional(readOnly = true)
    public List<OrderEntity> getOrdersForGuest(Long guestId, long actingUserId) {
        GuestEntity guest = guestRepository.findById(guestId)
                .orElseThrow(() -> EntityNotFoundException.guest(guestId));
        assertGuestOwnedByUser(guest, actingUserId);
        return orderRepository.findByGuestOrderByCreatedAtDesc(guest);
    }

    @Transactional
    public OrderEntity cancelOrder(Long orderId, long actingUserId) {
        OrderEntity order = orderRepository.findById(orderId)
                .orElseThrow(() -> EntityNotFoundException.order(orderId));
        assertOrderOwnedByUser(order, actingUserId);

        if (order.getStatus() == OrderStatus.COMPLETED) {
            throw BusinessRuleException.orderCannotCancelCompleted();
        }
        if (order.getStatus() == OrderStatus.PAID) {
            throw BusinessRuleException.orderCannotCancelPaid();
        }
        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw BusinessRuleException.orderAlreadyCancelled();
        }
        
        order.setStatus(OrderStatus.CANCELLED);
        OrderEntity saved = orderRepository.save(order);
        notificationPublisher.publishForOrder(
                saved,
                OrderNotificationPublisher.TYPE_ORDER_CANCELLED,
                "Заказ №" + saved.getId() + " отменён.");
        return saved;
    }

    @Transactional
    public OrderEntity markPaid(Long orderId, String stripeSessionId) {
        OrderEntity order = orderRepository.findById(orderId)
                .orElseThrow(() -> EntityNotFoundException.order(orderId));
        if (order.getStatus() == OrderStatus.PAID) {
            return order;
        }
        if (order.getStatus() != OrderStatus.CREATED) {
            throw BusinessRuleException.orderCannotPayInStatus(order.getStatus());
        }
        order.setStatus(OrderStatus.PAID);
        order.setExternalRef(stripeSessionId);
        OrderEntity saved = orderRepository.save(order);
        notificationPublisher.publishForOrder(
                saved,
                OrderNotificationPublisher.TYPE_ORDER_PAID,
                "Заказ №" + saved.getId() + " оплачен. Ожидайте выполнения.");
        applicationEventPublisher.publishEvent(new OrderPaidCommittedEvent(saved.getId()));
        return saved;
    }

    private static void assertGuestOwnedByUser(GuestEntity guest, long userId) {
        if (guest.getUser() == null || !guest.getUser().getId().equals(userId)) {
            throw BusinessRuleException.accessForbidden();
        }
    }

    private static void assertOrderOwnedByUser(OrderEntity order, long userId) {
        GuestEntity g = order.getGuest();
        if (g == null || g.getUser() == null || !g.getUser().getId().equals(userId)) {
            throw BusinessRuleException.accessForbidden();
        }
    }
}

