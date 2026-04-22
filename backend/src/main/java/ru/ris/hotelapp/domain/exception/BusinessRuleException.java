package ru.ris.hotelapp.domain.exception;

import org.springframework.http.HttpStatus;
import ru.ris.hotelapp.domain.model.OrderStatus;

/**
 * Нарушение бизнес-правила или неверный ввод (4xx).
 */
public final class BusinessRuleException extends DomainException {

    private BusinessRuleException(HttpStatus status, String code, String message) {
        super(status, code, message);
    }

    private BusinessRuleException(HttpStatus status, String code, String message, Throwable cause) {
        super(status, code, message, cause);
    }

    public static BusinessRuleException emailRequired() {
        return new BusinessRuleException(HttpStatus.BAD_REQUEST, "EMAIL_REQUIRED", "Email is required");
    }

    public static BusinessRuleException invalidCurrentPassword() {
        return new BusinessRuleException(HttpStatus.BAD_REQUEST, "INVALID_CURRENT_PASSWORD", "Неверный текущий пароль");
    }

    public static BusinessRuleException roomRequiredForOrder() {
        return new BusinessRuleException(
                HttpStatus.BAD_REQUEST,
                "ROOM_REQUIRED",
                "Укажите номер комнаты в профиле перед заказом услуг");
    }

    public static BusinessRuleException orderCannotCancelCompleted() {
        return new BusinessRuleException(HttpStatus.BAD_REQUEST, "ORDER_CANCEL_FORBIDDEN", "Cannot cancel completed order");
    }

    public static BusinessRuleException orderCannotCancelPaid() {
        return new BusinessRuleException(HttpStatus.BAD_REQUEST, "ORDER_CANCEL_FORBIDDEN", "Cannot cancel paid order");
    }

    public static BusinessRuleException orderAlreadyCancelled() {
        return new BusinessRuleException(HttpStatus.BAD_REQUEST, "ORDER_ALREADY_CANCELLED", "Order already cancelled");
    }

    public static BusinessRuleException orderCannotPayInStatus(OrderStatus status) {
        return new BusinessRuleException(
                HttpStatus.BAD_REQUEST,
                "ORDER_PAY_FORBIDDEN",
                "Order cannot be paid in current status: " + status);
    }

    public static BusinessRuleException orderOnlyCreatedPayable() {
        return new BusinessRuleException(
                HttpStatus.BAD_REQUEST,
                "ORDER_NOT_PAYABLE",
                "Only orders in CREATED status can be paid");
    }

    public static BusinessRuleException serviceInactiveInCatalog() {
        return new BusinessRuleException(HttpStatus.BAD_REQUEST, "SERVICE_INACTIVE", "Услуга недоступна в каталоге");
    }

    public static BusinessRuleException guestNotRegisteredForUser(Long userId) {
        return new BusinessRuleException(
                HttpStatus.BAD_REQUEST,
                "GUEST_PROFILE_MISSING",
                "Guest not found for user: " + userId);
    }

    public static BusinessRuleException guestProfileNotApplicable(Long userId) {
        return new BusinessRuleException(
                HttpStatus.BAD_REQUEST,
                "GUEST_PROFILE_NOT_APPLICABLE",
                "Guest profile not applicable for user: " + userId);
    }

    public static BusinessRuleException orderAccessDenied() {
        return new BusinessRuleException(
                HttpStatus.FORBIDDEN,
                "ORDER_ACCESS_DENIED",
                "Order does not belong to current user");
    }

    public static BusinessRuleException orderAccessDeniedRu() {
        return new BusinessRuleException(
                HttpStatus.FORBIDDEN,
                "ORDER_ACCESS_DENIED",
                "Заказ не принадлежит текущему пользователю");
    }

    /** Общий ответ при попытке доступа к чужому ресурсу (IDOR). */
    public static BusinessRuleException accessForbidden() {
        return new BusinessRuleException(HttpStatus.FORBIDDEN, "ACCESS_DENIED", "Доступ запрещён");
    }

    public static BusinessRuleException notificationsClearInvalid() {
        return new BusinessRuleException(
                HttpStatus.BAD_REQUEST,
                "NOTIFICATIONS_CLEAR_INVALID",
                "Укажите clearAll: true или непустой список ids");
    }

    public static BusinessRuleException invalidStripeSignature(Throwable cause) {
        return new BusinessRuleException(
                HttpStatus.BAD_REQUEST,
                "INVALID_STRIPE_SIGNATURE",
                "Invalid Stripe signature",
                cause);
    }

    public static BusinessRuleException stripeSessionRetrieveFailed(String message, Throwable cause) {
        return new BusinessRuleException(
                HttpStatus.BAD_REQUEST,
                "STRIPE_SESSION_RETRIEVE_FAILED",
                message,
                cause);
    }

    public static BusinessRuleException stripeOrderIdMissing() {
        return new BusinessRuleException(
                HttpStatus.BAD_REQUEST,
                "STRIPE_ORDER_METADATA_MISSING",
                "В сессии Stripe нет номера заказа");
    }

    public static BusinessRuleException paymentNotConfirmed(String payStatus) {
        return new BusinessRuleException(
                HttpStatus.BAD_REQUEST,
                "PAYMENT_NOT_CONFIRMED",
                "Оплата ещё не подтверждена (payment_status=" + payStatus + ")");
    }

    public static BusinessRuleException invalidOAuthHandshakeCode() {
        return new BusinessRuleException(
                HttpStatus.BAD_REQUEST,
                "OAUTH_CODE_INVALID",
                "Неверный или истёкший код входа. Повторите вход через Google.");
    }

    public static BusinessRuleException invalidAdminOrderTransition(OrderStatus from, OrderStatus to) {
        return new BusinessRuleException(
                HttpStatus.BAD_REQUEST,
                "ORDER_STATUS_TRANSITION",
                "Недопустимый переход статуса заказа: " + from + " → " + to);
    }
}
