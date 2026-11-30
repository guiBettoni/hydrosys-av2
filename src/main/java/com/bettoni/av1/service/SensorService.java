package com.bettoni.av1.service;

import com.bettoni.av1.dtos.SensorRecordDto;
import com.bettoni.av1.models.Sensor;
import com.bettoni.av1.repository.SensorRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.bettoni.av1.exception.ResourceNotFoundException;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class SensorService {

    private final SensorRepository sensorRepository;

    public SensorService(SensorRepository sensorRepository){
        this.sensorRepository = sensorRepository;
    }

    public Sensor create(SensorRecordDto dados) {
        Sensor sensor = new Sensor();
        sensor.setIdentificado(dados.identificado());
        if (dados.status() != null) sensor.setStatus(dados.status());
        if (dados.intervaloColeta() != null) sensor.setIntervaloColeta(dados.intervaloColeta());
        return sensorRepository.save(sensor);
    }

    public Sensor findById(UUID id){
        return sensorRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Sensor não encontrado"));
    }

    public List<Sensor> findAll(){
        return sensorRepository.findAll();
    }

    public Sensor update(UUID id, SensorRecordDto sensor){
        Sensor sensorExistente = findById(id);

        if (sensor.identificado() != null) {
            sensorExistente.setIdentificado(sensor.identificado());
        }
        if (sensor.intervaloColeta() != null) {
            sensorExistente.setIntervaloColeta(sensor.intervaloColeta());
        }
        if (sensor.status() != null) {
            sensorExistente.setStatus(sensor.status());
        }

        return sensorRepository.save(sensorExistente);
    }

    public void delete(UUID id){
        Sensor sensor = findById(id);
        sensorRepository.delete(sensor);
    }
}
