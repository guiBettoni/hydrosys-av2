package com.bettoni.av1.dtos;

import java.time.Instant;
import java.util.List;
import java.util.Map;

public record ErrorResponse(
        Instant timestamp,
        int status,
        String error,
        String path,
        Map<String, List<String>> details) {
}
