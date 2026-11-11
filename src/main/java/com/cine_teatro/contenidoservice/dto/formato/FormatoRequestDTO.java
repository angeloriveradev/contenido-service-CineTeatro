package com.cine_teatro.contenidoservice.dto.formato;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record FormatoRequestDTO(
        @NotBlank @Size(max = 100)
        String tipoFormato
) {
}
