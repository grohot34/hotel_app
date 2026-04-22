package ru.ris.hotelapp.api.dto;

/**
 * Публичный ключ VAPID (как в application.yml) для подписки в браузере.
 */
public record VapidPublicKeyResponse(String publicKey) {
}
