package com.multi.ecommerce.service;

import com.multi.ecommerce.dto.*;
import com.multi.ecommerce.entity.*;
import com.multi.ecommerce.exception.BusinessException;
import com.multi.ecommerce.repository.*;
import com.multi.ecommerce.security.JwtTokenProvider;
import com.multi.ecommerce.security.UsuarioPrincipal;
import com.multi.ecommerce.util.LoginAttemptService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

/** Implementa los ciclos de vida de la cuenta y delega la autenticación a Spring Security. */
@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private final UsuarioRepository usuarioRepository;
    private final ClienteRepository clienteRepository;
    private final RolRepository rolRepository;
    private final CarritoCompraRepository carritoRepository;
    private final PasswordResetTokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final LoginAttemptService loginAttemptService;

    public AuthService(UsuarioRepository usuarioRepository, ClienteRepository clienteRepository,
                       RolRepository rolRepository, CarritoCompraRepository carritoRepository,
                       PasswordResetTokenRepository tokenRepository, PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager, JwtTokenProvider jwtTokenProvider,
                       LoginAttemptService loginAttemptService) {
        this.usuarioRepository = usuarioRepository;
        this.clienteRepository = clienteRepository;
        this.rolRepository = rolRepository;
        this.carritoRepository = carritoRepository;
        this.tokenRepository = tokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtTokenProvider = jwtTokenProvider;
        this.loginAttemptService = loginAttemptService;
    }

    @Transactional
    public AuthResponse registrar(RegistroRequest req) {
        if (!req.getPassword().equals(req.getConfirmPassword())) {
            throw new BusinessException("Las contrasenas no coinciden");
        }
        if (usuarioRepository.existsByEmail(req.getEmail()) || clienteRepository.existsByEmail(req.getEmail())) {
            throw new BusinessException("El email ya esta registrado");
        }
        Rol rolUser = rolRepository.findByNombre("ROLE_USER")
                .orElseThrow(() -> new BusinessException("Rol ROLE_USER no configurado"));

        // Usuario y cliente se crean juntos: el segundo concentra los datos de compra y envío.
        Cliente cliente = new Cliente();
        cliente.setNombre(req.getNombre());
        cliente.setApellido(req.getApellido());
        cliente.setEmail(req.getEmail());
        cliente.setTelefono(req.getTelefono());
        cliente.setDireccion("Por definir");
        cliente.setBarrio("Por definir");
        cliente = clienteRepository.save(cliente);

        Usuario usuario = new Usuario();
        usuario.setEmail(req.getEmail());
        usuario.setPassword(passwordEncoder.encode(req.getPassword()));
        usuario.setNombre(req.getNombre());
        usuario.setApellido(req.getApellido());
        usuario.setTelefono(req.getTelefono());
        usuario.setRol(rolUser);
        usuario.setCliente(cliente);
        usuario.setEnabled(true);
        usuario = usuarioRepository.save(usuario);

        CarritoCompra carrito = new CarritoCompra();
        carrito.setCliente(cliente);
        carritoRepository.save(carrito);

        log.info("Usuario registrado: {}", req.getEmail());
        return loginInterno(req.getEmail(), req.getPassword());
    }

    public AuthResponse login(LoginRequest req) {
        if (loginAttemptService.isBlocked(req.getEmail())) {
            log.warn("Login bloqueado por intentos fallidos: {}", req.getEmail());
            throw new BusinessException("Cuenta temporalmente bloqueada. Intenta en 15 minutos.");
        }
        try {
            AuthResponse response = loginInterno(req.getEmail(), req.getPassword());
            loginAttemptService.loginSucceeded(req.getEmail());
            log.info("Login exitoso: {}", req.getEmail());
            return response;
        } catch (Exception ex) {
            loginAttemptService.loginFailed(req.getEmail());
            log.warn("Login fallido: {}", req.getEmail());
            throw ex;
        }
    }

    private AuthResponse loginInterno(String email, String password) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, password));
        String token = jwtTokenProvider.generarToken(auth);
        UsuarioPrincipal principal = (UsuarioPrincipal) auth.getPrincipal();
        Usuario u = principal.getUsuario();
        Integer idCliente = u.getCliente() != null ? u.getCliente().getIdCliente() : null;
        return new AuthResponse(token, u.getIdUsuario(), u.getEmail(),
                u.getNombre(), u.getRol().getNombre(), idCliente);
    }

    @Transactional
    public void solicitarRecuperacion(PasswordRecoveryRequest req) {
        // No revela si el correo existe para evitar la enumeración de cuentas.
        usuarioRepository.findByEmail(req.getEmail()).ifPresent(usuario -> {
            PasswordResetToken token = new PasswordResetToken();
            token.setUsuario(usuario);
            token.setToken(UUID.randomUUID().toString());
            token.setExpiraEn(LocalDateTime.now().plusHours(24));
            token.setUsado(false);
            tokenRepository.save(token);
            log.info("Token de recuperacion generado para {} (flujo preparado, envio email pendiente)", req.getEmail());
        });
    }
}
