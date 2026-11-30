package com.bettoni.av1.dtos;

import com.bettoni.av1.validation.OnCreate;
import jakarta.validation.constraints.*;
import lombok.Builder;

@Builder
public record SensorRecordDto(
        @NotNull(groups = OnCreate.class)
        @Size(max = 50)
        @Pattern(regexp = "(?s).*\\S.*", message = "nao pode estar em branco")
        String identificado,
        @Size(max = 20)
        @Pattern(regexp = "(?s).*\\S.*", message = "nao pode estar em branco")
        @Pattern(regexp = "ATIVO|INATIVO|MANUTENCAO", message = "valor fora das opcoes permitidas")
        String status,
        @Positive
        Integer intervaloColeta) {
}
