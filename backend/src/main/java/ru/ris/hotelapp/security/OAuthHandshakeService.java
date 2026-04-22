package ru.ris.hotelapp.security;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Одноразовый код вместо JWT в query string: короче URL, нет проблем с +/% в токене и лимитами редиректа.
 */
@Service
public class OAuthHandshakeService {

    private static final Logger log = LoggerFactory.getLogger(OAuthHandshakeService.class);
    private static final String PREFIX = "oauth:google:";
    private static final Duration TTL = Duration.ofMinutes(5);

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    public OAuthHandshakeService(StringRedisTemplate redisTemplate, ObjectMapper objectMapper) {
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
    }

    public String createHandshake(String jwt, String email) {
        String code = UUID.randomUUID().toString();
        try {
            String json = objectMapper.writeValueAsString(Map.of("token", jwt, "email", email));
            redisTemplate.opsForValue().set(PREFIX + code, json, TTL);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("OAuth handshake serialization failed", e);
        }
        return code;
    }

    public Optional<HandshakePayload> consume(String code) {
        if (code == null || code.isBlank()) {
            return Optional.empty();
        }
        String key = PREFIX + code;
        String json = redisTemplate.opsForValue().get(key);
        if (json == null) {
            return Optional.empty();
        }
        redisTemplate.delete(key);
        try {
            Map<String, String> map = objectMapper.readValue(json, new TypeReference<>() {});
            String token = map.get("token");
            String email = map.get("email");
            if (token == null || token.isBlank()) {
                return Optional.empty();
            }
            return Optional.of(new HandshakePayload(token, email != null ? email : ""));
        } catch (JsonProcessingException e) {
            log.warn("OAuth handshake parse failed: {}", e.getMessage());
            return Optional.empty();
        }
    }

    public record HandshakePayload(String accessToken, String email) {
    }
}
