package com.bettoni.av1.dtos;

import com.bettoni.av1.models.Abrigo;

import java.util.UUID;

public record AbrigoResponseDto(
        UUID id,
        String nome,
        String bairro,
        Integer capacidadeTotal,
        Integer ocupacaoAtual,
        boolean ativo,
        UUID enderecoId,
        String enderecoBairro,
        String enderecoRua,
        UUID usuarioId) {
    public static AbrigoResponseDto from(Abrigo abrigo) {
        var endereco = abrigo.getEndereco();
        return new AbrigoResponseDto(
                abrigo.getId(),
                abrigo.getNome(),
                abrigo.getBairro(),
                abrigo.getCapacidadeTotal(),
                abrigo.getOcupacaoAtual(),
                abrigo.isAtivo(),
                endereco.getId(),
                endereco.getBairro(),
                endereco.getRua(),
                abrigo.getUsuario() == null ? null : abrigo.getUsuario().getId());
    }
}
