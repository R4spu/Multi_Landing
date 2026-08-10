package com.multi.ecommerce.util;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas unitarias del bloqueo por intentos fallidos de login.
 */
class LoginAttemptServiceTest {

    private LoginAttemptService service;

    @BeforeEach
    void setUp() {
        service = new LoginAttemptService();
    }

    @Test
    @DisplayName("No bloquea un email sin intentos fallidos")
    void noBloqueaSinFallos() {
        assertFalse(service.isBlocked("user@multi.store"));
    }

    @Test
    @DisplayName("Bloquea tras 5 intentos fallidos consecutivos")
    void bloqueaTrasCincoFallos() {
        String email = "fail@multi.store";
        for (int i = 0; i < 5; i++) {
            service.loginFailed(email);
        }
        assertTrue(service.isBlocked(email));
    }

    @Test
    @DisplayName("Un login exitoso limpia el contador de fallos")
    void loginExitosoLimpiaContador() {
        String email = "ok@multi.store";
        for (int i = 0; i < 4; i++) {
            service.loginFailed(email);
        }
        service.loginSucceeded(email);
        assertFalse(service.isBlocked(email));
    }
}
