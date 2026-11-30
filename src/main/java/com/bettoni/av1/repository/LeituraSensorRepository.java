package com.bettoni.av1.repository;

import com.bettoni.av1.models.LeituraSensor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface LeituraSensorRepository extends JpaRepository<LeituraSensor, UUID> {
    List<LeituraSensor> findBySensorId(UUID sensorId);
}
