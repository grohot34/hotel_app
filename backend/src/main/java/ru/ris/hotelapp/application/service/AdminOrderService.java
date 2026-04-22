package ru.ris.hotelapp.application.service;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.ris.hotelapp.application.event.OrderCompletedCommittedEvent;
import ru.ris.hotelapp.api.dto.AdminOrderDto;
import ru.ris.hotelapp.api.dto.OrderItemDto;
import ru.ris.hotelapp.api.dto.PagedResponse;
import ru.ris.hotelapp.api.mapper.OrderMapper;
import ru.ris.hotelapp.domain.exception.BusinessRuleException;
import ru.ris.hotelapp.domain.exception.EntityNotFoundException;
import ru.ris.hotelapp.domain.model.OrderStatus;
import ru.ris.hotelapp.infrastructure.persistence.jpa.entity.OrderEntity;
import ru.ris.hotelapp.infrastructure.persistence.jpa.entity.OrderItemEntity;
import ru.ris.hotelapp.infrastructure.persistence.jpa.repository.OrderRepository;
import ru.ris.hotelapp.infrastructure.persistence.jpa.spec.AdminListSpecifications;
import ru.ris.hotelapp.support.paging.AdminPageables;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

@Service
public class AdminOrderService {

    private static final Set<String> ORDER_SORT_FIELDS = Set.of(
            "id",
            "createdAt",
            "totalAmount",
            "status",
            "guest.user.email",
            "room.number");

    private static final Set<OrderStatus> PIPELINE = EnumSet.of(
            OrderStatus.PAID,
            OrderStatus.ACCEPTED,
            OrderStatus.IN_PROGRESS
    );

    private final OrderRepository orderRepository;
    private final OrderMapper orderMapper;
    private final ApplicationEventPublisher applicationEventPublisher;

    public AdminOrderService(
            OrderRepository orderRepository,
            OrderMapper orderMapper,
            ApplicationEventPublisher applicationEventPublisher) {
        this.orderRepository = orderRepository;
        this.orderMapper = orderMapper;
        this.applicationEventPublisher = applicationEventPublisher;
    }

    @Transactional(readOnly = true)
    public PagedResponse<AdminOrderDto> listAll(
            int page, int size, String sort, String direction, String q) {
        var pageable = AdminPageables.build(
                page, size, sort, direction, "createdAt", Sort.Direction.DESC, ORDER_SORT_FIELDS);
        Specification<OrderEntity> spec = AdminListSpecifications.orderSearch(q);
        return PagedResponse.from(orderRepository.findAll(spec, pageable).map(this::toAdminDto));
    }

    @Transactional
    public AdminOrderDto updateStatus(Long orderId, OrderStatus target) {
        OrderEntity order = orderRepository.findById(orderId)
                .orElseThrow(() -> EntityNotFoundException.order(orderId));
        OrderStatus current = order.getStatus();
        if (!isAllowedAdminTransition(current, target)) {
            throw BusinessRuleException.invalidAdminOrderTransition(current, target);
        }
        order.setStatus(target);
        orderRepository.save(order);
        if (target == OrderStatus.COMPLETED && current != OrderStatus.COMPLETED) {
            applicationEventPublisher.publishEvent(new OrderCompletedCommittedEvent(orderId));
        }
        OrderEntity fresh = orderRepository.findOneForAdminById(orderId)
                .orElseThrow(() -> EntityNotFoundException.order(orderId));
        return toAdminDto(fresh);
    }

    private boolean isAllowedAdminTransition(OrderStatus from, OrderStatus to) {
        if (from == to) {
            return true;
        }
        return switch (from) {
            case CREATED -> to == OrderStatus.CANCELLED;
            case PAID -> to == OrderStatus.ACCEPTED
                    || to == OrderStatus.IN_PROGRESS
                    || to == OrderStatus.COMPLETED
                    || to == OrderStatus.CANCELLED;
            case ACCEPTED -> to == OrderStatus.IN_PROGRESS
                    || to == OrderStatus.COMPLETED
                    || to == OrderStatus.CANCELLED;
            case IN_PROGRESS -> to == OrderStatus.COMPLETED || to == OrderStatus.CANCELLED;
            case COMPLETED, CANCELLED -> false;
        };
    }

    private AdminOrderDto toAdminDto(OrderEntity o) {
        String email = o.getGuest().getUser().getEmail();
        String roomNumber = o.getRoom().getNumber();
        String scheduled = o.getScheduledFor() != null ? o.getScheduledFor().toString() : null;
        List<OrderItemDto> items = o.getItems().stream()
                .map(this::toItemDto)
                .toList();
        return new AdminOrderDto(
                o.getId(),
                o.getGuest().getId(),
                email,
                o.getRoom().getId(),
                roomNumber,
                o.getStatus().name(),
                o.getTotalAmount(),
                o.getCreatedAt(),
                scheduled,
                o.getExternalRef(),
                items
        );
    }

    private OrderItemDto toItemDto(OrderItemEntity e) {
        return orderMapper.toDto(e);
    }

    public long countPipelineOrders() {
        return orderRepository.countByStatusIn(PIPELINE);
    }

    public long countTotalOrders() {
        return orderRepository.count();
    }
}
