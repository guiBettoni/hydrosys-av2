package com.bettoni.av1.service;

import com.bettoni.av1.dtos.UsuarioRecordDto;
import com.bettoni.av1.models.Usuario;
import com.bettoni.av1.repository.UsuarioRepository;
import com.bettoni.av1.security.ProfileEnum;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.bettoni.av1.exception.ResourceNotFoundException;
import com.bettoni.av1.exception.AuthorizationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@Transactional
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Usuario create(UsuarioRecordDto dados) {
        ensureEmailAvailable(dados.email(), null);
        Usuario usuario = new Usuario();
        usuario.setNome(dados.nome());
        usuario.setEmail(dados.email());
        usuario.setSenhaHash(passwordEncoder.encode(dados.senha()));
        usuario.setProfiles(Set.of(ProfileEnum.ROLE_CIDADAO));
        return usuarioRepository.save(usuario);
    }

    public Usuario findById(UUID id) {
        return usuarioRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado"));
    }
    public List<Usuario> findAll(){
        return usuarioRepository.findAll();
    }

    public Usuario update(UUID id, UsuarioRecordDto usuario, boolean admin){
        Usuario usuarioExistente = findById(id);

        if (usuario.nome() != null) {
            usuarioExistente.setNome(usuario.nome());
        }
        if (usuario.email() != null) {
            ensureEmailAvailable(usuario.email(), id);
            usuarioExistente.setEmail(usuario.email());
        }
        if (usuario.senha() != null) {
            if (!admin && (usuario.senhaAtual() == null
                    || !passwordEncoder.matches(usuario.senhaAtual(), usuarioExistente.getSenhaHash()))) {
                throw new AuthorizationException("A senha atual não confere.");
            }
            if (!passwordEncoder.matches(usuario.senha(), usuarioExistente.getSenhaHash())) {
                usuarioExistente.setSenhaHash(passwordEncoder.encode(usuario.senha()));
            }
        }
        if (usuario.perfil() != null) {
            usuarioExistente.getProfiles().clear();
            usuarioExistente.getProfiles().add(ProfileEnum.from(usuario.perfil()));
        }
        if (usuario.ativo() != null) {
            usuarioExistente.setAtivo(usuario.ativo());
        }

        return usuarioRepository.save(usuarioExistente);
    }

    private void ensureEmailAvailable(String email, UUID currentUserId) {
        usuarioRepository.findByEmail(email)
                .filter(existing -> !existing.getId().equals(currentUserId))
                .ifPresent(existing -> {
                    throw new ResponseStatusException(
                            HttpStatus.CONFLICT,
                            "Já existe um usuário cadastrado com este e-mail.");
                });
    }

    public void delete(UUID id){
        Usuario usuario = findById(id);
        usuarioRepository.delete(usuario);
    }
}
