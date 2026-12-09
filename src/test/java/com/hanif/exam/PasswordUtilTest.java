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
}
