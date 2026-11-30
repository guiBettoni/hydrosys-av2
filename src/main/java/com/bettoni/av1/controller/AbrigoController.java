package com.bettoni.av1.controller;

import com.bettoni.av1.validation.OnCreate;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;

import com.bettoni.av1.dtos.AbrigoRecordDto;
import com.bettoni.av1.dtos.AbrigoResponseDto;
import com.bettoni.av1.dtos.EnderecoResponseDto;
import com.bettoni.av1.models.Abrigo;
import com.bettoni.av1.service.AbrigoService;
import com.bettoni.av1.security.AuthorizationService;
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
@RequestMapping("/abrigo")
public class AbrigoController {

    private final AbrigoService abrigoService;
    private final AuthorizationService authorizationService;

    public AbrigoController(AbrigoService abrigoService, AuthorizationService authorizationService) {
        this.abrigoService = abrigoService;
        this.authorizationService = authorizationService;
    }

    @PostMapping
    public ResponseEntity<AbrigoResponseDto> create(
            @RequestBody @Validated(OnCreate.class) AbrigoRecordDto abrigo) {
        Abrigo abrigoSalvo = abrigoService.create(abrigo,
                authorizationService.shelterOwnerForCreate(abrigo.usuarioId()));

        return ResponseEntity.status(HttpStatus.CREATED).body(AbrigoResponseDto.from(abrigoSalvo));
    }

    @GetMapping
    public ResponseEntity<List<AbrigoResponseDto>> findAll() {
        List<Abrigo> abrigos = authorizationService.isManager()
                ? abrigoService.findByUsuarioId(authorizationService.currentUserId())
                : abrigoService.findAll();
        List<AbrigoResponseDto> response = abrigos.stream()
                .map(AbrigoResponseDto::from)
                .toList();
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AbrigoResponseDto> findById(@PathVariable UUID id) {
        if (authorizationService.isManager()) {
            authorizationService.requireCanManageShelter(id);
        }
        return ResponseEntity.status(HttpStatus.OK)
                .body(AbrigoResponseDto.from(abrigoService.findById(id)));
    }

    @GetMapping("/{id}/endereco")
    public ResponseEntity<EnderecoResponseDto> findEnderecoByAbrigo(@PathVariable UUID id) {
        if (authorizationService.isManager()) {
            authorizationService.requireCanManageShelter(id);
        }
        return ResponseEntity.status(HttpStatus.OK)
                .body(EnderecoResponseDto.from(abrigoService.findById(id).getEndereco()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Void> update(
            @PathVariable UUID id,
            @RequestBody @Valid AbrigoRecordDto abrigo) {
        authorizationService.requireCanManageShelter(id);
        authorizationService.requireCanAssignShelter(abrigo.usuarioId());
        abrigoService.update(id, abrigo, abrigo.enderecoId());

        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        authorizationService.requireCanManageShelter(id);
        abrigoService.delete(id);

        return ResponseEntity.noContent().build();
    }

}
