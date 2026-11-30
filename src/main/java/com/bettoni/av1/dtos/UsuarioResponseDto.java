package com.bettoni.av1.dtos;

import com.bettoni.av1.models.Usuario;
import com.bettoni.av1.security.ProfileEnum;

import java.util.UUID;

public record UsuarioResponseDto(UUID id, String nome, String email, String perfil, boolean ativo) {
    public static UsuarioResponseDto from(Usuario usuario) {
        return new UsuarioResponseDto(
                usuario.getId(),
                usuario.getNome(),
                usuario.getEmail(),
                usuario.getProfiles().stream()
                        .findFirst()
                        .map(ProfileEnum::getValor)
                        .orElse(null),
                usuario.isAtivo());
    }
}
