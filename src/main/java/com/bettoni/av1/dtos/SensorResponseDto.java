package com.bettoni.av1.dtos;

import com.bettoni.av1.models.Sensor;

import java.util.UUID;

public record SensorResponseDto(UUID id, String identificado, String status, Integer intervaloColeta) {
    public static SensorResponseDto from(Sensor sensor) {
        return new SensorResponseDto(
                sensor.getId(),
                sensor.getIdentificado(),
                sensor.getStatus(),
                sensor.getIntervaloColeta());
    }
}
