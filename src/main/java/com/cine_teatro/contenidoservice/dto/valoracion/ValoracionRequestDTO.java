package com.cine_teatro.contenidoservice.dto.valoracion;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record ValoracionRequestDTO(
        @NotNull
        Integer idContenido,

        @NotNull @Min(1) @Max(5)
        Short puntuacion
) {
}
