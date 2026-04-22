package ru.ris.hotelapp.domain.exception;

import org.springframework.http.HttpStatus;

/**
 * Сущность не найдена — HTTP 404.
 */
public final class EntityNotFoundException extends DomainException {

    private EntityNotFoundException(String code, String message) {
        super(HttpStatus.NOT_FOUND, code, message);
    }

    public static EntityNotFoundException user(Long id) {
        return new EntityNotFoundException("USER_NOT_FOUND", "User not found: " + id);
    }

    public static EntityNotFoundException userByEmail(String email) {
        return new EntityNotFoundException("USER_NOT_FOUND", "User not found: " + email);
    }

    public static EntityNotFoundException guest(Long guestId) {
        return new EntityNotFoundException("GUEST_NOT_FOUND", "Guest not found: " + guestId);
    }

    public static EntityNotFoundException guestProfileForUser() {
        return new EntityNotFoundException("GUEST_PROFILE_NOT_FOUND", "Guest profile not found for user");
    }

    public static EntityNotFoundException order(Long orderId) {
        return new EntityNotFoundException("ORDER_NOT_FOUND", "Order not found: " + orderId);
    }

    public static EntityNotFoundException service(Long serviceId) {
        return new EntityNotFoundException("SERVICE_NOT_FOUND", "Service not found: " + serviceId);
    }

    public static EntityNotFoundException serviceByCatalogId(Long id) {
        return new EntityNotFoundException("SERVICE_NOT_FOUND", "Услуга не найдена: " + id);
    }

    public static EntityNotFoundException room(Long roomId) {
        return new EntityNotFoundException("ROOM_NOT_FOUND", "Room not found: " + roomId);
    }

    public static EntityNotFoundException roomNumber(String number) {
        return new EntityNotFoundException("ROOM_NUMBER_NOT_FOUND", "Номер комнаты не найден в отеле: " + number);
    }

    public static EntityNotFoundException roomNumberAtRegistration() {
        return new EntityNotFoundException(
                "ROOM_NUMBER_NOT_FOUND",
                "Номер комнаты не найден в отеле. Уточните номер (например 101) на стойке регистрации.");
    }

    public static EntityNotFoundException supportRequest(Long id) {
        return new EntityNotFoundException("SUPPORT_REQUEST_NOT_FOUND", "Обращение не найдено: " + id);
    }
}
