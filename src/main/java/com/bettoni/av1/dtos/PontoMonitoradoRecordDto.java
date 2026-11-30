package com.bettoni.av1.dtos;

import com.bettoni.av1.validation.OnCreate;
import jakarta.validation.constraints.*;

import java.util.UUID;
import lombok.Builder;

@Builder
public record PontoMonitoradoRecordDto(
        @NotNull(groups = OnCreate.class)
        @Size(max = 100)
        @Pattern(regexp = "(?s).*\\S.*", message = "nao pode estar em branco")
        String nome,
        @NotNull(groups = OnCreate.class)
        @Size(max = 100)
        @Pattern(regexp = "(?s).*\\S.*", message = "nao pode estar em branco")
        String bairro,
        @NotNull(groups = OnCreate.class)
        @DecimalMin("-90")
        @DecimalMax("90")
        Float latitude,
        @NotNull(groups = OnCreate.class)
        @DecimalMin("-180")
        @DecimalMax("180")
        Float longitude,
        @Size(max = 20)
        @Pattern(regexp = "(?s).*\\S.*", message = "nao pode estar em branco")
        @Pattern(regexp = "NORMAL|ATENCAO|CRITICO|EMERG?NCIA", message = "valor fora das opcoes permitidas")
        String statusAtual,
        @NotNull(groups = OnCreate.class)
        UUID enderecoId,
        @NotNull(groups = OnCreate.class)
        UUID sensorId) {
}
