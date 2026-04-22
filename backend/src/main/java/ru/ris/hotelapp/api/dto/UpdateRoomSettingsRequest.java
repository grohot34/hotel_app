package ru.ris.hotelapp.api.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

import java.math.BigDecimal;

public record UpdateRoomSettingsRequest(
        BigDecimal temperatureC,
        @Min(0) @Max(100) Integer lightingLevel,
        Boolean doNotDisturb,
        Boolean curtainsOpen,
        @Min(0) @Max(3) Integer fanSpeed
) {
}

