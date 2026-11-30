package com.bettoni.av1.dtos;

import com.bettoni.av1.validation.OnCreate;
import jakarta.validation.constraints.*;

import com.fasterxml.jackson.annotation.JsonAlias;

import java.time.LocalDateTime;
import java.util.UUID;
import lombok.Builder;

@Builder
public record AlertaRecordDto(
        @Size(max = 20)
        @Pattern(regexp = "(?s).*\\S.*", message = "nao pode estar em branco")
        @Pattern(regexp = "ATIVO|ENCERRADO|CANCELADO", message = "valor fora das opcoes permitidas")
        String status,
        @NotNull(groups = OnCreate.class)
        @Size(max = 30)
        @Pattern(regexp = "(?s).*\\S.*", message = "nao pode estar em branco")
        @Pattern(regexp = "SENSOR|MANUAL|AUTOMATICO", message = "valor fora das opcoes permitidas")
        String origem,
        @JsonAlias("datainicio")
        @NotNull(groups = OnCreate.class)
        LocalDateTime dataInicio,
        LocalDateTime dataEncerramento,
        Boolean ativo,
        @NotNull(groups = OnCreate.class)
        UUID pontoMonitoradoId) {
}
