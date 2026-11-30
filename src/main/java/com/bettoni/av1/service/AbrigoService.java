package com.bettoni.av1.service;

import com.bettoni.av1.dtos.AbrigoRecordDto;
import com.bettoni.av1.models.Abrigo;
import com.bettoni.av1.models.Endereco;
import com.bettoni.av1.models.Usuario;
import com.bettoni.av1.repository.AbrigoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.bettoni.av1.exception.ResourceNotFoundException;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class AbrigoService {

    private final AbrigoRepository abrigoRepository;
    private final EnderecoService enderecoService;
    private final UsuarioService usuarioService;

    public AbrigoService(
            AbrigoRepository abrigoRepository,
            EnderecoService enderecoService,
            UsuarioService usuarioService){
        this.abrigoRepository=abrigoRepository;
        this.enderecoService = enderecoService;
        this.usuarioService = usuarioService;
    }

    public Abrigo create(AbrigoRecordDto abrigoRecordDto, UUID usuarioId){
        Endereco endereco = enderecoService.findById(abrigoRecordDto.enderecoId());
        Abrigo abrigo = new Abrigo();

        abrigo.setNome(abrigoRecordDto.nome());
        abrigo.setBairro(abrigoRecordDto.bairro());
        abrigo.setCapacidadeTotal(abrigoRecordDto.capacidadeTotal());
        if (abrigoRecordDto.ocupacaoAtual() != null) {
            abrigo.setOcupacaoAtual(abrigoRecordDto.ocupacaoAtual());
        }
        if (abrigoRecordDto.ativo() != null) {
            abrigo.setAtivo(abrigoRecordDto.ativo());
        }
        abrigo.setEndereco(endereco);
        if (usuarioId != null) {
            Usuario usuario = usuarioService.findById(usuarioId);
            abrigo.setUsuario(usuario);
        }

        validarOcupacao(abrigo);
        return abrigoRepository.save(abrigo);
    }

    public Abrigo findById(UUID id){
        return abrigoRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Abrigo não encontrado"));
    }

    public List<Abrigo> findAll() {
        return abrigoRepository.findAll();
    }

    public List<Abrigo> findByUsuarioId(UUID usuarioId) {
        usuarioService.findById(usuarioId);
        return abrigoRepository.findByUsuarioId(usuarioId);
    }

    public Abrigo update(UUID id, AbrigoRecordDto abrigo, UUID enderecoId){
        Abrigo abrigoExistente = findById(id);

        if (abrigo.nome() != null) {
            abrigoExistente.setNome(abrigo.nome());
        }
        if (abrigo.ativo() != null) {
            abrigoExistente.setAtivo(abrigo.ativo());
        }
        if (abrigo.bairro() != null) {
            abrigoExistente.setBairro(abrigo.bairro());
        }
        if (abrigo.capacidadeTotal() != null) {
            abrigoExistente.setCapacidadeTotal(abrigo.capacidadeTotal());
        }
        if (abrigo.ocupacaoAtual() != null) {
            abrigoExistente.setOcupacaoAtual(abrigo.ocupacaoAtual());
        }
        if (enderecoId != null) {
            Endereco endereco = enderecoService.findById(enderecoId);
            abrigoExistente.setEndereco(endereco);
        }
        if (abrigo.usuarioId() != null) {
            Usuario usuario = usuarioService.findById(abrigo.usuarioId());
            abrigoExistente.setUsuario(usuario);
        }

        validarOcupacao(abrigoExistente);
        return abrigoRepository.save(abrigoExistente);
    }

    public void delete(UUID id){
        Abrigo abrigo = findById(id);
        abrigoRepository.delete(abrigo);
    }
    private void validarOcupacao(Abrigo abrigo) {
        if (abrigo.getOcupacaoAtual() > abrigo.getCapacidadeTotal()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "A ocupacao atual nao pode ultrapassar a capacidade total");
        }
    }
}
