package ru.ris.hotelapp.api.dto;

import jakarta.validation.constraints.NotNull;
import ru.ris.hotelapp.domain.model.OrderStatus;

public record UpdateOrderStatusRequest(@NotNull OrderStatus status) {
}
