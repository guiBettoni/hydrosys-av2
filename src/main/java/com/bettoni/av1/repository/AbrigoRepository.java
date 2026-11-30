package com.bettoni.av1.repository;

import com.bettoni.av1.models.Abrigo;
import com.bettoni.av1.projection.AbrigoSummary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface AbrigoRepository extends JpaRepository<Abrigo, UUID> {
    List<Abrigo> findByUsuarioId(UUID usuarioId);

    List<AbrigoSummary> findAllProjectedBy();
}
