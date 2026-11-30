package com.bettoni.av1.dtos;

import com.bettoni.av1.validation.OnCreate;
import jakarta.validation.constraints.*;
import lombok.Builder;

@Builder
public record EnderecoRecordDto(
        @NotNull(groups = OnCreate.class)
        @Size(max = 100)
        @Pattern(regexp = "(?s).*\\S.*", message = "nao pode estar em branco")
        String bairro,
        @NotNull(groups = OnCreate.class)
        @Size(max = 255)
        @Pattern(regexp = "(?s).*\\S.*", message = "nao pode estar em branco")
        String rua,
        @NotNull(groups = OnCreate.class)
        @DecimalMin("-90")
        @DecimalMax("90")
        Float latitude,
        @NotNull(groups = OnCreate.class)
        @DecimalMin("-180")
        @DecimalMax("180")
        Float longitude) {
}
