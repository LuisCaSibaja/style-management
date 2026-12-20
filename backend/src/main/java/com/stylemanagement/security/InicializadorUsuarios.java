package com.stylemanagement.security;

import com.stylemanagement.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

//para inicializar los usuarios admin y empleado con contraseñas predeterminadas al iniciar la aplicación
@Component
public class InicializadorUsuarios implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public InicializadorUsuarios(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        usuarioRepository.findByUsername("admin").ifPresent(u -> {
            if (!passwordEncoder.matches("admin123", u.getPasswordHash())) {
                u.setPasswordHash(passwordEncoder.encode("admin123"));
                usuarioRepository.save(u);
            }
        });
        usuarioRepository.findByUsername("empleado").ifPresent(u -> {
            if (!passwordEncoder.matches("empleado123", u.getPasswordHash())) {
                u.setPasswordHash(passwordEncoder.encode("empleado123"));
                usuarioRepository.save(u);
            }
        });
    }
}
