package com.bettoni.av1.dtos;

import com.bettoni.av1.validation.OnCreate;
import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.*;
import lombok.Builder;

@Builder
public record UsuarioRecordDto(
        @NotNull(groups = OnCreate.class)
        @Size(max = 100)
        @Pattern(regexp = "(?s).*\\S.*", message = "nao pode estar em branco")
        String nome,
        @NotNull(groups = OnCreate.class)
        @Size(max = 100)
        @Pattern(regexp = "(?s).*\\S.*", message = "nao pode estar em branco")
        @Email
        String email,
        String senhaAtual,
        @JsonAlias("senhaHash")
        @NotNull(groups = OnCreate.class)
        @Size(min = 8, max = 72)
        @Pattern(regexp = "(?s).*\\S.*", message = "nao pode estar em branco")
        String senha,
        @Size(max = 20)
        @Pattern(regexp = "(?s).*\\S.*", message = "nao pode estar em branco")
        @Pattern(regexp = "ROLE_ADMIN|ROLE_GESTOR_ABRIGO|ROLE_CIDADAO|ADMIN|GESTOR_ABRIGO|CIDADAO",
                message = "valor fora das opcoes permitidas")
        String perfil,
        Boolean ativo) {
}
