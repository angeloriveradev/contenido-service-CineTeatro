package com.cine_teatro.contenidoservice.dto.director;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record DirectorRequestDTO(
        @NotBlank @Size(max = 100)
        String nombre
) {
}
