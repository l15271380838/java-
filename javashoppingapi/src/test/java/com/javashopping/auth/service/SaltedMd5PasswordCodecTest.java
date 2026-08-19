package com.javashopping.auth.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class SaltedMd5PasswordCodecTest {

    private final SaltedMd5PasswordCodec codec = new SaltedMd5PasswordCodec();

    @Test
    void shouldMatchEncodedPasswordWithSameSalt() {
        String salt = codec.generateSalt();
        String hash = codec.encode("Admin@123", salt);

        assertTrue(codec.matches("Admin@123", salt, hash));
        assertFalse(codec.matches("Admin@124", salt, hash));
    }

    @Test
    void shouldGenerateDifferentHashesForDifferentSalts() {
        String hash1 = codec.encode("Admin@123", "salt-111122223333");
        String hash2 = codec.encode("Admin@123", "salt-444455556666");

        assertNotEquals(hash1, hash2);
    }
}
