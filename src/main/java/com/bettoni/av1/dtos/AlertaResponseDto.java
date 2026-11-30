package com.bettoni.av1.dtos;

import com.bettoni.av1.models.Alerta;

import java.time.LocalDateTime;
import java.util.UUID;

public record AlertaResponseDto(
        UUID id,
        String status,
        String origem,
        LocalDateTime dataInicio,
        LocalDateTime dataEncerramento,
        Boolean ativo,
        UUID pontoMonitoradoId) {
    public static AlertaResponseDto from(Alerta alerta) {
        return new AlertaResponseDto(
                alerta.getId(),
                alerta.getStatus(),
                alerta.getOrigem(),
                alerta.getDataInicio(),
                alerta.getDataEncerramento(),
                alerta.getAtivo(),
                alerta.getPontoMonitorado().getId());
    }
}
