package com.bettoni.av1.service;

import com.bettoni.av1.dtos.AlertaRecordDto;
import com.bettoni.av1.models.Alerta;
import com.bettoni.av1.models.PontoMonitorado;
import com.bettoni.av1.repository.AlertaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.bettoni.av1.exception.ResourceNotFoundException;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class AlertaService {
    private final AlertaRepository alertaRepository;
    private final PontoMonitoradoService pontoMonitoradoService;

    public AlertaService(
            AlertaRepository alertaRepository,
            PontoMonitoradoService pontoMonitoradoService){
        this.alertaRepository=alertaRepository;
        this.pontoMonitoradoService=pontoMonitoradoService;
    }

    public Alerta create(AlertaRecordDto alertaRecordDto){
        PontoMonitorado pontoMonitorado = pontoMonitoradoService.findById(alertaRecordDto.pontoMonitoradoId());
        Alerta alerta = new Alerta();

        if (alertaRecordDto.status() != null) {
            alerta.setStatus(alertaRecordDto.status());
        }
        alerta.setOrigem(alertaRecordDto.origem());
        alerta.setDataInicio(alertaRecordDto.dataInicio());
        alerta.setDataEncerramento(alertaRecordDto.dataEncerramento());
        if (alertaRecordDto.ativo() != null) {
            alerta.setAtivo(alertaRecordDto.ativo());
        }
        alerta.setPontoMonitorado(pontoMonitorado);

        return alertaRepository.save(alerta);
    }

    public Alerta findById(UUID id){
        return alertaRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Alerta não encontrado"));
    }

    public List<Alerta> findAll(){
        return alertaRepository.findAll();
    }

    public List<Alerta> findByPontoMonitoradoId(UUID pontoMonitoradoId) {
        pontoMonitoradoService.findById(pontoMonitoradoId);
        return alertaRepository.findByPontoMonitoradoId(pontoMonitoradoId);
    }

    public Alerta update(
            UUID id,
            AlertaRecordDto alerta,
            UUID pontoMonitoradoId){
        Alerta alertaExistente = findById(id);

        if (alerta.status() != null) {
            alertaExistente.setStatus(alerta.status());
        }
        if (alerta.ativo() != null) {
            alertaExistente.setAtivo(alerta.ativo());
        }
        if (alerta.dataInicio() != null) {
            alertaExistente.setDataInicio(alerta.dataInicio());
        }
        if (alerta.dataEncerramento() != null) {
            alertaExistente.setDataEncerramento(alerta.dataEncerramento());
        }
        if (alerta.origem() != null) {
            alertaExistente.setOrigem(alerta.origem());
        }
        if (pontoMonitoradoId != null) {
            PontoMonitorado pontoMonitorado = pontoMonitoradoService.findById(pontoMonitoradoId);
            alertaExistente.setPontoMonitorado(pontoMonitorado);
        }

        return alertaRepository.save(alertaExistente);
    }

    public void delete(UUID id){
        Alerta alerta = findById(id);
        alertaRepository.delete(alerta);
    }


}
