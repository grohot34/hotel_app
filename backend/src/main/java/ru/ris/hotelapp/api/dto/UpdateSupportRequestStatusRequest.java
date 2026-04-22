package ru.ris.hotelapp.api.dto;

import jakarta.validation.constraints.NotNull;
import ru.ris.hotelapp.domain.model.SupportRequestStatus;

public record UpdateSupportRequestStatusRequest(@NotNull SupportRequestStatus status) {
}
