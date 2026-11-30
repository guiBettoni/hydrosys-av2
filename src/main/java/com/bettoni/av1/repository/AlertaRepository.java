package com.bettoni.av1.repository;

import com.bettoni.av1.models.Alerta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface AlertaRepository extends JpaRepository<Alerta, UUID> {
    List<Alerta> findByPontoMonitoradoId(UUID pontoMonitoradoId);
}
