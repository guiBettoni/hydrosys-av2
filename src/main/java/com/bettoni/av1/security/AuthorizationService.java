package com.bettoni.av1.security;

import com.bettoni.av1.exception.AuthorizationException;
import com.bettoni.av1.exception.ResourceNotFoundException;
import com.bettoni.av1.repository.AbrigoRepository;
import com.bettoni.av1.dtos.UsuarioRecordDto;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class AuthorizationService {
    private final AbrigoRepository abrigoRepository;

    public AuthorizationService(AbrigoRepository abrigoRepository) {
        this.abrigoRepository = abrigoRepository;
    }

    public boolean isAdmin() {
        return hasAuthority(ProfileEnum.ROLE_ADMIN);
    }

    public boolean isManager() {
        return hasAuthority(ProfileEnum.ROLE_GESTOR_ABRIGO);
    }

    public UUID currentUserId() {
        UsuarioPrincipal principal = currentPrincipal();
        return principal.getId();
    }

    public UUID shelterOwnerForCreate(UUID requestedOwnerId) {
        if (isAdmin()) {
            return requestedOwnerId;
        }
        requireManager();
        UUID currentId = currentUserId();
        if (requestedOwnerId != null && !requestedOwnerId.equals(currentId)) {
            throw new AuthorizationException("Gestores só podem atribuir abrigos ao próprio perfil.");
        }
        return currentId;
    }

    public void requireCanManageShelter(UUID shelterId) {
        if (isAdmin()) {
            return;
        }
        requireManager();
        var shelter = abrigoRepository.findById(shelterId)
                .orElseThrow(() -> new ResourceNotFoundException("Abrigo não encontrado."));
        if (shelter.getUsuario() == null || !shelter.getUsuario().getId().equals(currentUserId())) {
            throw new AuthorizationException(
                    "Acesso negado: você não possui permissão para alterar este abrigo.");
        }
    }

    public void requireCanAssignShelter(UUID requestedOwnerId) {
        if (isAdmin() || requestedOwnerId == null) {
            return;
        }
        if (!isManager() || !requestedOwnerId.equals(currentUserId())) {
            throw new AuthorizationException("Não é permitido alterar o responsável deste abrigo.");
        }
    }

    public void requireCanReadOrUpdateUser(UUID userId) {
        if (!isAdmin() && !userId.equals(currentUserId())) {
            throw new AuthorizationException("Só é permitido acessar o próprio perfil.");
        }
    }

    public void requireCanUpdateUser(UUID userId, UsuarioRecordDto dados) {
        requireCanReadOrUpdateUser(userId);
        if (!isAdmin() && (dados.perfil() != null || dados.ativo() != null)) {
            throw new AuthorizationException("Somente ADMIN pode alterar perfil ou status da conta.");
        }
    }

    private void requireManager() {
        if (!isManager()) {
            throw new AuthorizationException("Apenas ADMIN ou GESTOR_ABRIGO pode gerenciar abrigos.");
        }
    }

    private boolean hasAuthority(ProfileEnum profile) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null && authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals(profile.name()));
    }

    private UsuarioPrincipal currentPrincipal() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof UsuarioPrincipal principal)) {
            throw new AuthorizationException("Usuário autenticado não identificado.");
        }
        return principal;
    }
}
