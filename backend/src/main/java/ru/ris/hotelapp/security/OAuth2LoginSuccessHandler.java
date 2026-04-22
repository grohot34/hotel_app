package ru.ris.hotelapp.security;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import ru.ris.hotelapp.application.service.oauth.GoogleOAuthUserProvisioningService;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Component
public class OAuth2LoginSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private static final Logger log = LoggerFactory.getLogger(OAuth2LoginSuccessHandler.class);

    private final JwtTokenProvider jwtTokenProvider;
    private final UserDetailsService userDetailsService;
    private final OAuthHandshakeService handshakeService;
    private final GoogleOAuthUserProvisioningService googleProvisioning;
    private final String configuredFrontendUrl;

    public OAuth2LoginSuccessHandler(
            JwtTokenProvider jwtTokenProvider,
            UserDetailsService userDetailsService,
            OAuthHandshakeService handshakeService,
            GoogleOAuthUserProvisioningService googleProvisioning,
            @Value("${app.frontend-url:http://localhost:5173}") String configuredFrontendUrl) {
        this.jwtTokenProvider = jwtTokenProvider;
        this.userDetailsService = userDetailsService;
        this.handshakeService = handshakeService;
        this.googleProvisioning = googleProvisioning;
        this.configuredFrontendUrl = trimTrailingSlash(configuredFrontendUrl);
    }

    private static String trimTrailingSlash(String url) {
        if (url == null || url.isEmpty()) {
            return url;
        }
        return url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
    }

    /**
     * Редирект с JWT должен вести на тот же origin (схема + хост + порт), с которого шёл OAuth,
     * иначе токен окажется в localStorage другого origin (например http://localhost vs :5173).
     * Если вход через Google открыт напрямую на порту backend (8080), без reverse proxy —
     * используем {@code app.frontend-url}.
     */
    private String resolveRedirectBase(HttpServletRequest request) {
        boolean behindProxy = StringUtils.hasText(request.getHeader("X-Forwarded-Host"))
                || StringUtils.hasText(request.getHeader("Forwarded"));
        if (!behindProxy && request.getServerPort() == 8080) {
            return configuredFrontendUrl;
        }
        StringBuffer fullUrl = request.getRequestURL();
        String uri = request.getRequestURI();
        if (fullUrl != null && uri != null && fullUrl.length() >= uri.length()) {
            int baseLen = fullUrl.length() - uri.length();
            if (baseLen > 0) {
                return trimTrailingSlash(fullUrl.substring(0, baseLen));
            }
        }
        return configuredFrontendUrl;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {
        try {
            OAuth2User oauth2User = (OAuth2User) authentication.getPrincipal();
            Object rawEmail = oauth2User.getAttribute("email");
            String email = rawEmail != null ? EmailNormalization.normalize(rawEmail.toString()) : null;
            if (email == null || email.isBlank()) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Email not provided by Google");
                return;
            }

            Object rawName = oauth2User.getAttribute("name");
            String fullName = rawName != null && !rawName.toString().isBlank()
                    ? rawName.toString().trim()
                    : email;
            googleProvisioning.ensureUserAndGuest(email, fullName);

            UserDetails userDetails = userDetailsService.loadUserByUsername(email);
            String token = jwtTokenProvider.generateToken(
                    new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities()));

            String base = resolveRedirectBase(request);
            String url;
            try {
                String code = handshakeService.createHandshake(token, email);
                url = base + "/oauth-callback?oauth=" + code;
            } catch (Exception redisEx) {
                log.warn("OAuth Redis handshake failed, falling back to token in URL: {}", redisEx.getMessage());
                url = base + "/oauth-callback?token=" + URLEncoder.encode(token, StandardCharsets.UTF_8)
                        + "&email=" + URLEncoder.encode(email, StandardCharsets.UTF_8);
            }
            getRedirectStrategy().sendRedirect(request, response, url);
        } catch (Exception e) {
            log.error("OAuth2 success handler failed (JWT/redirect): {}", e.getMessage(), e);
            String ctx = request.getContextPath();
            response.sendRedirect((ctx == null || ctx.isEmpty() ? "" : ctx) + "/login?error");
        }
    }
}
