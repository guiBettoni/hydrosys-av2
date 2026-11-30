package com.bettoni.av1.dtos;

import java.util.UUID;

public record LoginResponse(UUID id, String nome, String email, String perfil) {
}
