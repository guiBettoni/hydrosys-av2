package com.bettoni.av1.service;

import com.bettoni.av1.dtos.PontoMonitoradoRecordDto;
import com.bettoni.av1.models.Endereco;
import com.bettoni.av1.models.PontoMonitorado;
import com.bettoni.av1.models.Sensor;
import com.bettoni.av1.repository.PontoMonitoradoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.bettoni.av1.exception.ResourceNotFoundException;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class PontoMonitoradoService {

    private final PontoMonitoradoRepository pontoMonitoradoRepository;
    private final EnderecoService enderecoService;
    private final SensorService sensorService;

    public PontoMonitoradoService(
            PontoMonitoradoRepository pontoMonitoradoRepository,
            EnderecoService enderecoService,
            SensorService sensorService) {
        this.pontoMonitoradoRepository = pontoMonitoradoRepository;
        this.enderecoService = enderecoService;
        this.sensorService = sensorService;
    }

    public PontoMonitorado create(
            PontoMonitoradoRecordDto pontoMonitoradoRecordDto){
        Endereco endereco = enderecoService.findById(pontoMonitoradoRecordDto.enderecoId());
        Sensor sensor = sensorService.findById(pontoMonitoradoRecordDto.sensorId());
        PontoMonitorado pontoMonitorado = new PontoMonitorado();

        pontoMonitorado.setNome(pontoMonitoradoRecordDto.nome());
        pontoMonitorado.setBairro(pontoMonitoradoRecordDto.bairro());
        pontoMonitorado.setLatitude(pontoMonitoradoRecordDto.latitude());
        pontoMonitorado.setLongitude(pontoMonitoradoRecordDto.longitude());
        if (pontoMonitoradoRecordDto.statusAtual() != null) {
            pontoMonitorado.setStatusAtual(pontoMonitoradoRecordDto.statusAtual());
        }
        pontoMonitorado.setEndereco(endereco);
        pontoMonitorado.setSensor(sensor);

        return pontoMonitoradoRepository.save(pontoMonitorado);
    }

    public PontoMonitorado findById(UUID id){
        return pontoMonitoradoRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Ponto não encontrado"));
    }

    public List<PontoMonitorado> findAll(){
        return pontoMonitoradoRepository.findAll();
    }

    public PontoMonitorado update(
            UUID id,
            PontoMonitoradoRecordDto pontoMonitorado,
            UUID enderecoId,
            UUID sensorId){
        PontoMonitorado pontoExistente = findById(id);

        if (pontoMonitorado.nome() != null) {
            pontoExistente.setNome(pontoMonitorado.nome());
        }
        if (pontoMonitorado.bairro() != null) {
            pontoExistente.setBairro(pontoMonitorado.bairro());
        }
        if (pontoMonitorado.latitude() != null) {
            pontoExistente.setLatitude(pontoMonitorado.latitude());
        }
        if (pontoMonitorado.longitude() != null) {
            pontoExistente.setLongitude(pontoMonitorado.longitude());
        }
        if (pontoMonitorado.statusAtual() != null) {
            pontoExistente.setStatusAtual(pontoMonitorado.statusAtual());
        }
        if (sensorId != null) {
            Sensor sensor = sensorService.findById(sensorId);
            pontoExistente.setSensor(sensor);
        }
        if (enderecoId != null) {
            Endereco endereco = enderecoService.findById(enderecoId);
            pontoExistente.setEndereco(endereco);
        }

        return pontoMonitoradoRepository.save(pontoExistente);
    }

    public void delete(UUID id){
        PontoMonitorado pontoMonitorado = findById(id);
        pontoMonitoradoRepository.delete(pontoMonitorado);
    }

}
