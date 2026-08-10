package com.multi.ecommerce.config;

import com.multi.ecommerce.entity.Rol;
import com.multi.ecommerce.entity.Usuario;
import com.multi.ecommerce.repository.RolRepository;
import com.multi.ecommerce.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Al arrancar: asegura roles ROLE_USER/ROLE_ADMIN y crea el admin inicial si falta.
 * Credenciales: admin@multi.store / Admin123!
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final RolRepository rolRepository;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(RolRepository rolRepository, UsuarioRepository usuarioRepository,
                           PasswordEncoder passwordEncoder) {
        this.rolRepository = rolRepository;
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (!rolRepository.findByNombre("ROLE_ADMIN").isPresent()) {
            Rol admin = new Rol();
            admin.setNombre("ROLE_ADMIN");
            rolRepository.save(admin);
        }
        if (!rolRepository.findByNombre("ROLE_USER").isPresent()) {
            Rol user = new Rol();
            user.setNombre("ROLE_USER");
            rolRepository.save(user);
        }
        if (!usuarioRepository.existsByEmail("admin@multi.store")) {
            Rol adminRol = rolRepository.findByNombre("ROLE_ADMIN").orElseThrow();
            Usuario admin = new Usuario();
            admin.setEmail("admin@multi.store");
            admin.setPassword(passwordEncoder.encode("Admin123!"));
            admin.setNombre("Admin");
            admin.setApellido("Multi");
            admin.setTelefono("3000000000");
            admin.setRol(adminRol);
            admin.setEnabled(true);
            usuarioRepository.save(admin);
            log.info("Usuario admin creado: admin@multi.store / Admin123!");
        }
    }
}
