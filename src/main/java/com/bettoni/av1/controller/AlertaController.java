package com.bettoni.av1.controller;

import com.bettoni.av1.validation.OnCreate;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;

import com.bettoni.av1.dtos.AlertaRecordDto;
import com.bettoni.av1.dtos.AlertaResponseDto;
import com.bettoni.av1.models.Alerta;
import com.bettoni.av1.service.AlertaService;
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
@RequestMapping("/alerta")
public class AlertaController {

    private final AlertaService alertaService;

    public AlertaController(AlertaService alertaService) {
        this.alertaService = alertaService;
    }

    @PostMapping
    public ResponseEntity<AlertaResponseDto> create(
            @RequestBody @Validated(OnCreate.class) AlertaRecordDto alerta) {
        Alerta alertaSalvo = alertaService.create(alerta);

        return ResponseEntity.status(HttpStatus.CREATED).body(AlertaResponseDto.from(alertaSalvo));
    }

    @GetMapping
    public ResponseEntity<List<AlertaResponseDto>> findAll() {
        List<AlertaResponseDto> alertas = alertaService.findAll().stream()
                .map(AlertaResponseDto::from)
                .toList();
        return ResponseEntity.status(HttpStatus.OK).body(alertas);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AlertaResponseDto> findById(@PathVariable UUID id) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(AlertaResponseDto.from(alertaService.findById(id)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Void> update(
            @PathVariable UUID id,
            @RequestBody @Valid AlertaRecordDto alerta) {
        alertaService.update(id, alerta, alerta.pontoMonitoradoId());

        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        alertaService.delete(id);

        return ResponseEntity.noContent().build();
    }

}
