package com.bettoni.av1.controller;

import com.bettoni.av1.validation.OnCreate;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;

import com.bettoni.av1.dtos.SensorRecordDto;
import com.bettoni.av1.dtos.LeituraSensorResponseDto;
import com.bettoni.av1.dtos.SensorResponseDto;
import com.bettoni.av1.models.Sensor;
import com.bettoni.av1.service.LeituraSensorService;
import com.bettoni.av1.service.SensorService;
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
@RequestMapping("/sensor")
public class SensorController {

    private final SensorService sensorService;
    private final LeituraSensorService leituraSensorService;

    public SensorController(
            SensorService sensorService,
            LeituraSensorService leituraSensorService) {
        this.sensorService = sensorService;
        this.leituraSensorService = leituraSensorService;
    }

    @PostMapping
    public ResponseEntity<SensorResponseDto> create(
            @RequestBody @Validated(OnCreate.class) SensorRecordDto sensor) {
        Sensor sensorSalvo = sensorService.create(sensor);

        return ResponseEntity.status(HttpStatus.CREATED).body(SensorResponseDto.from(sensorSalvo));
    }

    @GetMapping
    public ResponseEntity<List<SensorResponseDto>> findAll() {
        List<SensorResponseDto> sensores = sensorService.findAll().stream()
                .map(SensorResponseDto::from)
                .toList();
        return ResponseEntity.status(HttpStatus.OK).body(sensores);
    }

    @GetMapping("/{id}")
    public ResponseEntity<SensorResponseDto> findById(@PathVariable UUID id) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(SensorResponseDto.from(sensorService.findById(id)));
    }

    @GetMapping("/{id}/leituras")
    public ResponseEntity<List<LeituraSensorResponseDto>> findLeiturasBySensor(@PathVariable UUID id) {
        List<LeituraSensorResponseDto> leituras = leituraSensorService.findBySensorId(id).stream()
                .map(LeituraSensorResponseDto::from)
                .toList();
        return ResponseEntity.status(HttpStatus.OK).body(leituras);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Void> update(
            @PathVariable UUID id,
            @RequestBody @Valid SensorRecordDto sensor) {
        sensorService.update(id, sensor);

        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        sensorService.delete(id);

        return ResponseEntity.noContent().build();
    }

}
