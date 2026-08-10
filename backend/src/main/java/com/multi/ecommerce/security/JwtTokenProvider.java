package com.multi.ecommerce.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;

/** Crea y verifica JWT firmados; el token contiene identidad y rol, no datos sensibles. */
@Component
public class JwtTokenProvider {

    private final SecretKey key;
    private final long expirationMs;

    public JwtTokenProvider(
            @Value("${multi.jwt.secret}") String secret,
            @Value("${multi.jwt.expiration-ms}") long expirationMs) {
        byte[] bytes = secret.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        // HS256 exige al menos 256 bits; esta normalización evita fallos de arranque con claves cortas.
        if (bytes.length < 32) {
            bytes = java.util.Arrays.copyOf(bytes, 32);
        }
        this.key = Keys.hmacShaKeyFor(bytes);
        this.expirationMs = expirationMs;
    }

    public String generarToken(Authentication authentication) {
        UsuarioPrincipal principal = (UsuarioPrincipal) authentication.getPrincipal();
        Date now = new Date();
        Date expiry = new Date(now.getTime() + expirationMs);
        return Jwts.builder()
                .subject(principal.getUsername())
                .claim("idUsuario", principal.getUsuario().getIdUsuario())
                .claim("rol", principal.getUsuario().getRol().getNombre())
                .claim("idCliente", principal.getUsuario().getCliente() != null
                        ? principal.getUsuario().getCliente().getIdCliente() : null)
                .issuedAt(now)
                .expiration(expiry)
                .signWith(key)
                .compact();
    }

    public String obtenerEmail(String token) {
        return parseClaims(token).getSubject();
    }

    public boolean validarToken(String token) {
        try {
            parseClaims(token);
            return true;
        } catch (Exception ex) {
            return false;
        }
    }

    private Claims parseClaims(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
