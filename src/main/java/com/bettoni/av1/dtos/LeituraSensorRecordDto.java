package com.bettoni.av1.dtos;

import com.bettoni.av1.validation.OnCreate;
import jakarta.validation.constraints.*;

import java.time.LocalDateTime;
import java.util.UUID;
import lombok.Builder;

@Builder
public record LeituraSensorRecordDto(
        @NotNull(groups = OnCreate.class)
        @PositiveOrZero
        Float valorDistanciaCm,
        @NotNull(groups = OnCreate.class)
        @PositiveOrZero
        Float nivelAguaCm,
        LocalDateTime dataHora,
        Boolean valida,
        Boolean simulacao,
        @NotNull(groups = OnCreate.class)
        UUID sensorId) {
}
