package com.cine_teatro.contenidoservice.dto.genero;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record GeneroRequestDTO(
        @NotBlank @Size(max = 50)
        String nombre
) {
}
