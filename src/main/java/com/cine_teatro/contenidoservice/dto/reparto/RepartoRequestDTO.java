package com.cine_teatro.contenidoservice.dto.reparto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RepartoRequestDTO(
        @NotBlank @Size(max = 100)
        String nombreActor
) {
}
