package ru.ris.hotelapp.api.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import ru.ris.hotelapp.domain.model.ServiceCategory;

import java.math.BigDecimal;
import java.time.LocalTime;

public record UpsertServiceRequest(
        @NotBlank @Size(max = 64) String code,
        @NotBlank @Size(max = 255) String name,
        @Size(max = 1024) String description,
        @Size(max = 8000) String longDescription,
        @NotNull ServiceCategory category,
        @NotNull @DecimalMin("0.0") BigDecimal basePrice,
        boolean active,
        LocalTime availableFrom,
        LocalTime availableTo
) {
}
