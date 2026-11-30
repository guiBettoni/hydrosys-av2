package com.bettoni.av1.controller;

import com.bettoni.av1.validation.OnCreate;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;

import com.bettoni.av1.dtos.EnderecoRecordDto;
import com.bettoni.av1.dtos.EnderecoResponseDto;
import com.bettoni.av1.models.Endereco;
import com.bettoni.av1.service.EnderecoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/endereco")
public class EnderecoController {

    private final EnderecoService enderecoService;

    public EnderecoController(EnderecoService enderecoService) {
        this.enderecoService = enderecoService;
    }

    @PostMapping
    public ResponseEntity<EnderecoResponseDto> create(
            @RequestBody @Validated(OnCreate.class) EnderecoRecordDto endereco) {
        Endereco enderecoSalvo = enderecoService.create(endereco);

        return ResponseEntity.status(HttpStatus.CREATED).body(EnderecoResponseDto.from(enderecoSalvo));
    }

    @GetMapping
    public ResponseEntity<List<EnderecoResponseDto>> findAll() {
        List<EnderecoResponseDto> enderecos = enderecoService.findAll().stream()
                .map(EnderecoResponseDto::from)
                .toList();
        return ResponseEntity.status(HttpStatus.OK).body(enderecos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<EnderecoResponseDto> findById(@PathVariable UUID id) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(EnderecoResponseDto.from(enderecoService.findById(id)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Void> update(
            @PathVariable UUID id,
            @RequestBody @Valid EnderecoRecordDto endereco) {
        enderecoService.update(id, endereco);

        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        enderecoService.delete(id);

        return ResponseEntity.noContent().build();
    }

}
