package com.bettoni.av1.dtos;

import com.bettoni.av1.validation.OnCreate;
import jakarta.validation.constraints.*;
import lombok.Builder;

import java.util.UUID;

@Builder
public record AbrigoRecordDto(
        @NotNull(groups = OnCreate.class)
        @Size(max = 100)
        @Pattern(regexp = "(?s).*\\S.*", message = "nao pode estar em branco")
        String nome,
        @NotNull(groups = OnCreate.class)
        @Size(max = 100)
        @Pattern(regexp = "(?s).*\\S.*", message = "nao pode estar em branco")
        String bairro,
        @NotNull(groups = OnCreate.class)
        @Positive
        Integer capacidadeTotal,
        @PositiveOrZero
        Integer ocupacaoAtual,
        Boolean ativo,
        @NotNull(groups = OnCreate.class)
        UUID enderecoId,
        UUID usuarioId) {
}
