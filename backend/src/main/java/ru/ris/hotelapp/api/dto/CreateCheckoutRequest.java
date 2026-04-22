package ru.ris.hotelapp.api.dto;

import jakarta.validation.constraints.NotNull;

public record CreateCheckoutRequest(@NotNull Long orderId) {
}
