package ru.ris.hotelapp.domain.exception;

import org.springframework.http.HttpStatus;

/**
 * Конфликт с текущим состоянием ресурса — HTTP 409.
 */
public final class ConflictException extends DomainException {

    private ConflictException(String code, String message) {
        super(HttpStatus.CONFLICT, code, message);
    }

    public static ConflictException userAlreadyExists(String email) {
        return new ConflictException("USER_ALREADY_EXISTS", "User already exists: " + email);
    }

    public static ConflictException serviceCodeTaken(String code) {
        return new ConflictException("SERVICE_CODE_TAKEN", "Услуга с кодом уже существует: " + code);
    }

    public static ConflictException serviceCodeTakenByOther(String code) {
        return new ConflictException("SERVICE_CODE_TAKEN", "Код занят другой услугой: " + code);
    }
}
