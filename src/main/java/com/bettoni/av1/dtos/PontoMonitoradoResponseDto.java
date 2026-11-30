package com.bettoni.av1.dtos;

import com.bettoni.av1.models.PontoMonitorado;

import java.util.UUID;

public record PontoMonitoradoResponseDto(
        UUID id,
        String nome,
        String bairro,
        Float latitude,
        Float longitude,
        String statusAtual,
        UUID enderecoId,
        UUID sensorId) {
    public static PontoMonitoradoResponseDto from(PontoMonitorado ponto) {
        return new PontoMonitoradoResponseDto(
                ponto.getId(),
                ponto.getNome(),
                ponto.getBairro(),
                ponto.getLatitude(),
                ponto.getLongitude(),
                ponto.getStatusAtual(),
                ponto.getEndereco().getId(),
                ponto.getSensor().getId());
    }
}
