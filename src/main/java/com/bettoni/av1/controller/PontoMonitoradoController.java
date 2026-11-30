package com.bettoni.av1.controller;

import com.bettoni.av1.validation.OnCreate;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;

import com.bettoni.av1.dtos.PontoMonitoradoRecordDto;
import com.bettoni.av1.dtos.AlertaResponseDto;
import com.bettoni.av1.dtos.EnderecoResponseDto;
import com.bettoni.av1.dtos.PontoMonitoradoResponseDto;
import com.bettoni.av1.dtos.SensorResponseDto;
import com.bettoni.av1.models.PontoMonitorado;
import com.bettoni.av1.service.AlertaService;
import com.bettoni.av1.service.PontoMonitoradoService;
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
@RequestMapping("/pontomonitorado")
public class PontoMonitoradoController {

    private final PontoMonitoradoService pontoMonitoradoService;
    private final AlertaService alertaService;

    public PontoMonitoradoController(
            PontoMonitoradoService pontoMonitoradoService,
            AlertaService alertaService) {
        this.pontoMonitoradoService = pontoMonitoradoService;
        this.alertaService = alertaService;
    }

    @PostMapping
    public ResponseEntity<PontoMonitoradoResponseDto> create(
            @RequestBody @Validated(OnCreate.class) PontoMonitoradoRecordDto pontoMonitorado) {
        PontoMonitorado pontoMonitoradoSalvo = pontoMonitoradoService.create(pontoMonitorado);

        return ResponseEntity.status(HttpStatus.CREATED).body(PontoMonitoradoResponseDto.from(pontoMonitoradoSalvo));
    }

    @GetMapping
    public ResponseEntity<List<PontoMonitoradoResponseDto>> findAll() {
        List<PontoMonitoradoResponseDto> pontos = pontoMonitoradoService.findAll().stream()
                .map(PontoMonitoradoResponseDto::from)
                .toList();
        return ResponseEntity.status(HttpStatus.OK).body(pontos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PontoMonitoradoResponseDto> findById(@PathVariable UUID id) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(PontoMonitoradoResponseDto.from(pontoMonitoradoService.findById(id)));
    }

    @GetMapping("/{id}/sensor")
    public ResponseEntity<SensorResponseDto> findSensorByPontoMonitorado(@PathVariable UUID id) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(SensorResponseDto.from(pontoMonitoradoService.findById(id).getSensor()));
    }

    @GetMapping("/{id}/alertas")
    public ResponseEntity<List<AlertaResponseDto>> findAlertasByPontoMonitorado(@PathVariable UUID id) {
        List<AlertaResponseDto> alertas = alertaService.findByPontoMonitoradoId(id).stream()
                .map(AlertaResponseDto::from)
                .toList();
        return ResponseEntity.status(HttpStatus.OK).body(alertas);
    }

    @GetMapping("/{id}/endereco")
    public ResponseEntity<EnderecoResponseDto> findEnderecoByPontoMonitorado(@PathVariable UUID id) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(EnderecoResponseDto.from(pontoMonitoradoService.findById(id).getEndereco()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Void> update(
            @PathVariable UUID id,
            @RequestBody @Valid PontoMonitoradoRecordDto pontoMonitorado) {
        pontoMonitoradoService.update(
                id,
                pontoMonitorado,
                pontoMonitorado.enderecoId(),
                pontoMonitorado.sensorId());

        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        pontoMonitoradoService.delete(id);

        return ResponseEntity.noContent().build();
    }

}
