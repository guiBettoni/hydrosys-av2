package com.bettoni.av1.service;

import com.bettoni.av1.dtos.EnderecoRecordDto;
import com.bettoni.av1.models.Endereco;
import com.bettoni.av1.repository.EnderecoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.bettoni.av1.exception.ResourceNotFoundException;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class EnderecoService {

    private final EnderecoRepository enderecoRepository;

    public EnderecoService(EnderecoRepository enderecoRepository) {
        this.enderecoRepository = enderecoRepository;
    }

    public Endereco create(EnderecoRecordDto dados) {
        Endereco endereco = new Endereco();
        endereco.setBairro(dados.bairro());
        endereco.setRua(dados.rua());
        endereco.setLatitude(dados.latitude());
        endereco.setLongitude(dados.longitude());
        return enderecoRepository.save(endereco);
    }

    public Endereco findById(UUID id) {
        return enderecoRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Endereço não encontrado"));
    }

    public List<Endereco> findAll() {
        return enderecoRepository.findAll();
    }

    public Endereco update(UUID id, EnderecoRecordDto endereco) {
        Endereco enderecoExistente = findById(id);

        if (endereco.rua() != null) {
            enderecoExistente.setRua(endereco.rua());
        }
        if (endereco.bairro() != null) {
            enderecoExistente.setBairro(endereco.bairro());
        }
        if (endereco.latitude() != null) {
            enderecoExistente.setLatitude(endereco.latitude());
        }
        if (endereco.longitude() != null) {
            enderecoExistente.setLongitude(endereco.longitude());
        }

        return enderecoRepository.save(enderecoExistente);
    }

    public void delete(UUID id){
        Endereco endereco = findById(id);
        enderecoRepository.delete(endereco);
    }
}
