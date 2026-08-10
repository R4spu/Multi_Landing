package com.multi.ecommerce.controller;

import com.multi.ecommerce.dto.*;
import com.multi.ecommerce.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/** Expone los flujos públicos de registro, autenticación y recuperación de acceso. */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> registrar(@Valid @RequestBody RegistroRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.registrar(req));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest req) {
        return ResponseEntity.ok(authService.login(req));
    }

    @PostMapping("/password-recovery")
    public ResponseEntity<Map<String, String>> recuperar(@Valid @RequestBody PasswordRecoveryRequest req) {
        authService.solicitarRecuperacion(req);
        return ResponseEntity.ok(Map.of(
                "message", "Si el email existe, recibiras instrucciones (flujo preparado para implementacion futura)"));
    }
}
