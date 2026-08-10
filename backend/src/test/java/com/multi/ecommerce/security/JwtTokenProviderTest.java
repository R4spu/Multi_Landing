package com.multi.ecommerce.security;

import com.multi.ecommerce.entity.Rol;
import com.multi.ecommerce.entity.Usuario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas unitarias de generación y validación de JWT.
 */
class JwtTokenProviderTest {

    private JwtTokenProvider provider;

    @BeforeEach
    void setUp() {
        // Secreto de al menos 32 bytes (requisito HMAC-SHA)
        provider = new JwtTokenProvider(
                "MultiEcommerceTestSecretKeyForJWTMustBeLongEnough!!",
                3_600_000L
        );
    }

    @Test
    @DisplayName("Genera un token JWT válido a partir de Authentication")
    void generarYValidarToken() {
        Rol rol = new Rol();
        rol.setNombre("ROLE_USER");

        Usuario usuario = new Usuario();
        usuario.setIdUsuario(10L);
        usuario.setEmail("cliente@multi.store");
        usuario.setPassword("encoded");
        usuario.setNombre("Cliente");
        usuario.setApellido("Prueba");
        usuario.setTelefono("3001234567");
        usuario.setRol(rol);
        usuario.setEnabled(true);

        UsuarioPrincipal principal = new UsuarioPrincipal(usuario);
        Authentication auth = new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities());

        String token = provider.generarToken(auth);

        assertNotNull(token);
        assertTrue(provider.validarToken(token));
        assertEquals("cliente@multi.store", provider.obtenerEmail(token));
    }

    @Test
    @DisplayName("Rechaza un token malformado")
    void tokenInvalidoNoPasaValidacion() {
        assertFalse(provider.validarToken("esto.no.es.un.jwt.valido"));
    }
}
