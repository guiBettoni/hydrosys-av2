package com.bettoni.av1.dtos;

import com.bettoni.av1.models.Endereco;

import java.util.UUID;

public record EnderecoResponseDto(UUID id, String bairro, String rua, Float latitude, Float longitude) {
    public static EnderecoResponseDto from(Endereco endereco) {
        return new EnderecoResponseDto(
                endereco.getId(),
                endereco.getBairro(),
                endereco.getRua(),
                endereco.getLatitude(),
                endereco.getLongitude());
    }
}
