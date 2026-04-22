package ru.ris.hotelapp.api.dto;

import java.math.BigDecimal;

public record RoomSettingsDto(
        Long roomId,
        BigDecimal temperatureC,
        Integer lightingLevel,
        boolean doNotDisturb,
        Boolean curtainsOpen,
        Integer fanSpeed
) {
}

