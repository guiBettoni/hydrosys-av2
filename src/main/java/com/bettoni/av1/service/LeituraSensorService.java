package com.bettoni.av1.service;

import com.bettoni.av1.dtos.LeituraSensorRecordDto;
import com.bettoni.av1.models.LeituraSensor;
import com.bettoni.av1.models.Sensor;
import com.bettoni.av1.repository.LeituraSensorRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.bettoni.av1.exception.ResourceNotFoundException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class LeituraSensorService {
    private final LeituraSensorRepository leituraSensorRepository;
    private final SensorService sensorService;

    public LeituraSensorService(
            LeituraSensorRepository leituraSensorRepository,
            SensorService sensorService) {
        this.leituraSensorRepository = leituraSensorRepository;
        this.sensorService = sensorService;
    }

    public LeituraSensor create(
            LeituraSensorRecordDto leituraSensorRecordDto){
        Sensor sensor = sensorService.findById(leituraSensorRecordDto.sensorId());
        LeituraSensor leituraSensor = new LeituraSensor();

        leituraSensor.setValorDistanciaCm(leituraSensorRecordDto.valorDistanciaCm());
        leituraSensor.setNivelAguaCm(leituraSensorRecordDto.nivelAguaCm());
        leituraSensor.setDataHora(leituraSensorRecordDto.dataHora() != null ? leituraSensorRecordDto.dataHora() : LocalDateTime.now());
        if (leituraSensorRecordDto.valida() != null) {
            leituraSensor.setValida(leituraSensorRecordDto.valida());
        }
        if (leituraSensorRecordDto.simulacao() != null) {
            leituraSensor.setSimulacao(leituraSensorRecordDto.simulacao());
        }
        leituraSensor.setSensor(sensor);

        return leituraSensorRepository.save(leituraSensor);
    }

    public LeituraSensor findById(UUID id){
        return leituraSensorRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Leitura não encontrada"));
    }

    public List<LeituraSensor> findAll(){
        return leituraSensorRepository.findAll();
    }

    public List<LeituraSensor> findBySensorId(UUID sensorId) {
        sensorService.findById(sensorId);
        return leituraSensorRepository.findBySensorId(sensorId);
    }

    public LeituraSensor update(
            UUID id,
            LeituraSensorRecordDto leituraSensor,
            UUID sensorId){
        LeituraSensor leituraExistente = findById(id);

        if (leituraSensor.valorDistanciaCm() != null) {
            leituraExistente.setValorDistanciaCm(leituraSensor.valorDistanciaCm());
        }
        if (leituraSensor.dataHora() != null) {
            leituraExistente.setDataHora(leituraSensor.dataHora());
        }
        if (leituraSensor.nivelAguaCm() != null) {
            leituraExistente.setNivelAguaCm(leituraSensor.nivelAguaCm());
        }
        if (leituraSensor.simulacao() != null) {
            leituraExistente.setSimulacao(leituraSensor.simulacao());
        }
        if (leituraSensor.valida() != null) {
            leituraExistente.setValida(leituraSensor.valida());
        }
        if (sensorId != null) {
            Sensor sensor = sensorService.findById(sensorId);
            leituraExistente.setSensor(sensor);
        }

        return leituraSensorRepository.save(leituraExistente);

    }

    public void delete(UUID id){
        LeituraSensor leituraSensor = findById(id);
        leituraSensorRepository.delete(leituraSensor);
    }
}
