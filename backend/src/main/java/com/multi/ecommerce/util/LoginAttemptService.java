package com.multi.ecommerce.util;

import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Controla intentos fallidos de login en memoria.
 * Tras 5 fallos bloquea el email durante 15 minutos.
 */
@Component
public class LoginAttemptService {

    private static final int MAX_ATTEMPTS = 5;
    private static final long LOCK_MINUTES = 15;

    private final Map<String, AttemptInfo> attempts = new ConcurrentHashMap<>();

    /** Limpia el contador cuando el login es correcto. */
    public void loginSucceeded(String email) {
        attempts.remove(email.toLowerCase());
    }

    /** Incrementa fallos para el email dado. */
    public void loginFailed(String email) {
        String key = email.toLowerCase();
        AttemptInfo info = attempts.computeIfAbsent(key, k -> new AttemptInfo());
        info.count++;
        info.lastAttempt = Instant.now();
    }

    /** true si el email supera el máximo de intentos y el bloqueo sigue vigente. */
    public boolean isBlocked(String email) {
        AttemptInfo info = attempts.get(email.toLowerCase());
        if (info == null || info.count < MAX_ATTEMPTS) {
            return false;
        }
        if (Instant.now().isAfter(info.lastAttempt.plusSeconds(LOCK_MINUTES * 60))) {
            attempts.remove(email.toLowerCase());
            return false;
        }
        return true;
    }

    private static class AttemptInfo {
        int count;
        Instant lastAttempt = Instant.now();
    }
}
