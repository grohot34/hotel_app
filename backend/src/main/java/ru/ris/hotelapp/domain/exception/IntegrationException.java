package ru.ris.hotelapp.domain.exception;

import org.springframework.http.HttpStatus;

/**
 * Ошибка внешней интеграции или конфигурации платёжного провайдера.
 */
public final class IntegrationException extends DomainException {

    private IntegrationException(HttpStatus status, String code, String message) {
        super(status, code, message);
    }

    private IntegrationException(HttpStatus status, String code, String message, Throwable cause) {
        super(status, code, message, cause);
    }

    public static IntegrationException stripeNotConfigured() {
        return new IntegrationException(
                HttpStatus.SERVICE_UNAVAILABLE,
                "STRIPE_NOT_CONFIGURED",
                "Stripe is not configured (stripe.secret-key)");
    }

    public static IntegrationException stripeWebhookNotConfigured() {
        return new IntegrationException(
                HttpStatus.SERVICE_UNAVAILABLE,
                "STRIPE_WEBHOOK_NOT_CONFIGURED",
                "Stripe webhook secret is not configured");
    }

    public static IntegrationException stripeSessionCreationFailed(String message, Throwable cause) {
        return new IntegrationException(
                HttpStatus.BAD_GATEWAY,
                "STRIPE_SESSION_FAILED",
                "Failed to create Stripe session: " + message,
                cause);
    }
}
