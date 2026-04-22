package ru.ris.hotelapp.api.controller;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import ru.ris.hotelapp.api.dto.CreateOrderRequest;
import ru.ris.hotelapp.api.dto.OrderDto;
import ru.ris.hotelapp.api.mapper.OrderMapper;
import ru.ris.hotelapp.application.service.OrderService;
import ru.ris.hotelapp.security.HotelUserPrincipal;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {

    private final OrderService orderService;
    private final OrderMapper orderMapper;

    public OrderController(OrderService orderService, OrderMapper orderMapper) {
        this.orderService = orderService;
        this.orderMapper = orderMapper;
    }

    @PostMapping
    public ResponseEntity<OrderDto> createOrder(
            @AuthenticationPrincipal UserDetails principal,
            @Valid @RequestBody CreateOrderRequest request) {
        if (!(principal instanceof HotelUserPrincipal user)) {
            return ResponseEntity.status(401).build();
        }
        var order = orderService.createOrder(request, user.getId());
        var dto = orderMapper.toDto(order);
        return ResponseEntity.created(URI.create("/api/v1/orders/" + order.getId()))
                .body(dto);
    }

    @GetMapping("/by-guest/{guestId}")
    public ResponseEntity<List<OrderDto>> getOrdersForGuest(
            @AuthenticationPrincipal UserDetails principal,
            @PathVariable Long guestId) {
        if (!(principal instanceof HotelUserPrincipal user)) {
            return ResponseEntity.status(401).build();
        }
        var orders = orderService.getOrdersForGuest(guestId, user.getId())
                .stream()
                .map(orderMapper::toDto)
                .toList();
        return ResponseEntity.ok(orders);
    }

    @PostMapping("/{orderId}/cancel")
    public ResponseEntity<OrderDto> cancelOrder(
            @AuthenticationPrincipal UserDetails principal,
            @PathVariable Long orderId) {
        if (!(principal instanceof HotelUserPrincipal user)) {
            return ResponseEntity.status(401).build();
        }
        var order = orderService.cancelOrder(orderId, user.getId());
        return ResponseEntity.ok(orderMapper.toDto(order));
    }
}
