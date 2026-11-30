package com.bettoni.av1.repository;

import com.bettoni.av1.models.PontoMonitorado;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface PontoMonitoradoRepository extends JpaRepository<PontoMonitorado, UUID> {
}
