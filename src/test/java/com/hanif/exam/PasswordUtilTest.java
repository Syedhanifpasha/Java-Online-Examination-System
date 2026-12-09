package com.hanif.exam;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PasswordUtilTest {
    @Test void hashesAreUniqueAndPasswordsCanBeVerified() {
        String first = PasswordUtil.hash("StrongPass123");
        String second = PasswordUtil.hash("StrongPass123");
        assertNotEquals(first, second, "A new random salt should be generated each time");
        assertTrue(PasswordUtil.verify("StrongPass123", first));
        assertFalse(PasswordUtil.verify("WrongPassword", first));
    }

    @Test void rejectsShortPasswords() {
        assertThrows(IllegalArgumentException.class, () -> PasswordUtil.hash("short"));
    }

    @Test void rejectsNullAndMalformedStoredValues() {
        assertFalse(PasswordUtil.verify(null, "120000:abc:def"));
        assertFalse(PasswordUtil.verify("StrongPass123", null));
        assertFalse(PasswordUtil.verify("StrongPass123", "not-a-valid-hash"));
        assertFalse(PasswordUtil.verify("StrongPass123", "not-a-number:abc:def"));
    }

    @Test void rejectsIncorrectPasswordEvenWithValidStoredHash() {
        String stored = PasswordUtil.hash("AnotherStrong123");
        assertFalse(PasswordUtil.verify("AnotherStrong124", stored));
    }
}