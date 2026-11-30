package com.bettoni.av1.dtos;

import com.bettoni.av1.models.LeituraSensor;

import java.time.LocalDateTime;
import java.util.UUID;

public record LeituraSensorResponseDto(
        UUID id,
        Float valorDistanciaCm,
        Float nivelAguaCm,
        LocalDateTime dataHora,
        Boolean valida,
        Boolean simulacao,
        UUID sensorId) {
    public static LeituraSensorResponseDto from(LeituraSensor leitura) {
        return new LeituraSensorResponseDto(
                leitura.getId(),
                leitura.getValorDistanciaCm(),
                leitura.getNivelAguaCm(),
                leitura.getDataHora(),
                leitura.getValida(),
                leitura.getSimulacao(),
                leitura.getSensor().getId());
    }
}
