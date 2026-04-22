package ru.ris.hotelapp.api.controller;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.ris.hotelapp.api.dto.AuthRequest;
import ru.ris.hotelapp.api.dto.AuthResponse;
import ru.ris.hotelapp.api.dto.OAuthGoogleExchangeRequest;
import ru.ris.hotelapp.api.dto.OAuthGoogleExchangeResponse;
import ru.ris.hotelapp.api.dto.RegisterRequest;
import ru.ris.hotelapp.application.service.AuthService;
import ru.ris.hotelapp.domain.exception.BusinessRuleException;
import ru.ris.hotelapp.security.OAuthHandshakeService;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;
    private final OAuthHandshakeService oAuthHandshakeService;

    public AuthController(AuthService authService, OAuthHandshakeService oAuthHandshakeService) {
        this.authService = authService;
        this.oAuthHandshakeService = oAuthHandshakeService;
    }

    @PostMapping("/register")
    public ResponseEntity<Void> register(@Valid @RequestBody RegisterRequest request) {
        authService.registerGuest(request);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody AuthRequest request) {
        String token = authService.login(request);
        return ResponseEntity.ok(new AuthResponse(token, "Bearer"));
    }

    /**
     * Обмен одноразового кода после редиректа с Google (см. {@link ru.ris.hotelapp.security.OAuth2LoginSuccessHandler}).
     */
    @PostMapping("/google-exchange")
    public ResponseEntity<OAuthGoogleExchangeResponse> googleExchange(@Valid @RequestBody OAuthGoogleExchangeRequest request) {
        return oAuthHandshakeService.consume(request.code())
                .map(p -> ResponseEntity.ok(new OAuthGoogleExchangeResponse(p.accessToken(), "Bearer", p.email())))
                .orElseThrow(BusinessRuleException::invalidOAuthHandshakeCode);
    }
}

