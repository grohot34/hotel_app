package ru.ris.hotelapp;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertTrue;

class BcryptSeedVerifyTest {

    @Test
    void v2SeedHashMatchesPassword123() {
        var enc = new BCryptPasswordEncoder();
        assertTrue(
                enc.matches(
                        "password123",
                        "$2a$10$0ordy2nAH1.1GHlOXIhU9.IdfYidqVWa0O4vIFa422Hpe3zHYtETG"),
                "Flyway V11 hash must match README password (password123)");
    }
}
