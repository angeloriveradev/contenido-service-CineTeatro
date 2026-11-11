package com.cine_teatro.contenidoservice.dto.contenido;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.util.Set;

public record ContenidoRequestDTO(
        @NotBlank @Size(max = 100)
        String titulo,

        @NotBlank @Pattern(regexp = "pelicula|obra_teatro")
        String tipoContenido,

        @Positive
        Short duracionMinutos,

        @NotNull @Min(0) @Max(18)
        Short clasificacionEdad,

        @NotBlank
        String sinopsis,

        @NotBlank @Size(max = 500)
        String posterUrl,

        @NotNull
        Set<Integer> generoIds,

        @NotNull
        Set<Integer> directorIds,

        @NotNull
        Set<Integer> formatoIds,

        @NotNull
        Set<Integer> repartoIds
) {
}
