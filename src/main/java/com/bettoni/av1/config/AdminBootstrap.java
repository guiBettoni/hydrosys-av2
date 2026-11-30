package com.bettoni.av1.config;

import com.bettoni.av1.models.Usuario;
import com.bettoni.av1.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AdminBootstrap {
    @Bean
    public ApplicationRunner bootstrapAdmin(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            @Value("${hydrosys.bootstrap-admin.email:}") String email,
            @Value("${hydrosys.bootstrap-admin.password:}") String password) {
        return arguments -> {
            if (email.isBlank() && password.isBlank()) {
                return;
            }
            if (email.isBlank() || password.isBlank()) {
                throw new IllegalStateException(
                        "Defina BOOTSTRAP_ADMIN_EMAIL e BOOTSTRAP_ADMIN_PASSWORD juntos.");
            }
            if (usuarioRepository.findByEmail(email).isPresent()) {
                return;
            }
            Usuario admin = new Usuario();
            admin.setNome("Administrador HydroSys");
            admin.setEmail(email);
            admin.setSenhaHash(passwordEncoder.encode(password));
            admin.setPerfil("ADMIN");
            admin.setAtivo(true);
            usuarioRepository.save(admin);
        };
    }
}
