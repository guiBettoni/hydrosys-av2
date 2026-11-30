package com.bettoni.av1.controller;

import com.bettoni.av1.validation.OnCreate;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;

import com.bettoni.av1.dtos.LeituraSensorRecordDto;
import com.bettoni.av1.dtos.LeituraSensorResponseDto;
import com.bettoni.av1.models.LeituraSensor;
import com.bettoni.av1.service.LeituraSensorService;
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
@RequestMapping("/leiturasensor")
public class LeituraSensorController {

    private final LeituraSensorService leituraSensorService;

    public LeituraSensorController(LeituraSensorService leituraSensorService) {
        this.leituraSensorService = leituraSensorService;
    }

    @PostMapping
    public ResponseEntity<LeituraSensorResponseDto> create(
            @RequestBody @Validated(OnCreate.class) LeituraSensorRecordDto leituraSensor) {
        LeituraSensor leituraSensorSalva = leituraSensorService.create(leituraSensor);

        return ResponseEntity.status(HttpStatus.CREATED).body(LeituraSensorResponseDto.from(leituraSensorSalva));
    }

    @GetMapping
    public ResponseEntity<List<LeituraSensorResponseDto>> findAll() {
        List<LeituraSensorResponseDto> leituras = leituraSensorService.findAll().stream()
                .map(LeituraSensorResponseDto::from)
                .toList();
        return ResponseEntity.status(HttpStatus.OK).body(leituras);
    }

    @GetMapping("/{id}")
    public ResponseEntity<LeituraSensorResponseDto> findById(@PathVariable UUID id) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(LeituraSensorResponseDto.from(leituraSensorService.findById(id)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Void> update(
            @PathVariable UUID id,
            @RequestBody @Valid LeituraSensorRecordDto leituraSensor) {
        leituraSensorService.update(
                id,
                leituraSensor,
                leituraSensor.sensorId());

        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        leituraSensorService.delete(id);

        return ResponseEntity.noContent().build();
    }

}
