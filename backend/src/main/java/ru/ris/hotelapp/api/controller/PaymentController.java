package ru.ris.hotelapp.api.controller;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import ru.ris.hotelapp.api.dto.CheckoutSessionResponse;
import ru.ris.hotelapp.api.dto.ConfirmSessionRequest;
import ru.ris.hotelapp.api.dto.CreateCheckoutRequest;
import ru.ris.hotelapp.application.service.PaymentService;

@RestController
@RequestMapping("/api/v1/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/checkout-session")
    public ResponseEntity<CheckoutSessionResponse> createCheckoutSession(@Valid @RequestBody CreateCheckoutRequest request) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        String url = paymentService.createCheckoutSession(request.orderId(), email);
        return ResponseEntity.ok(new CheckoutSessionResponse(url));
    }

    /**
     * Подтверждение оплаты после редиректа с Stripe Checkout (когда webhook до бэкенда не доходит — localhost, Docker без публичного URL).
     */
    @PostMapping("/confirm-session")
    public ResponseEntity<Void> confirmSession(@Valid @RequestBody ConfirmSessionRequest request) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        paymentService.confirmPaidCheckoutSession(request.sessionId(), email);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/webhook")
    public ResponseEntity<String> stripeWebhook(
            @RequestBody String payload,
            @RequestHeader(value = "Stripe-Signature", required = false) String stripeSignature) {
        if (stripeSignature == null || stripeSignature.isBlank()) {
            return ResponseEntity.badRequest().body("Missing Stripe-Signature");
        }
        paymentService.handleStripeWebhook(payload, stripeSignature);
        return ResponseEntity.ok("ok");
    }
}
