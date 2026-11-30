package com.bettoni.av1.security;

import com.bettoni.av1.models.Usuario;
import com.bettoni.av1.repository.UsuarioRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {
    private final UsuarioRepository usuarioRepository;

    public UserDetailsServiceImpl(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Credenciais inválidas."));
        try {
            ProfileEnum.from(usuario.getPerfil());
        } catch (IllegalArgumentException exception) {
            throw new UsernameNotFoundException("Credenciais inválidas.", exception);
        }
        return new UsuarioPrincipal(usuario);
    }
}
