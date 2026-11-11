package com.cine_teatro.contenidoservice.dto.valoracion;

public record ValoracionResponseDTO(
        Integer idValoracion,
        Integer idContenido,
        Short puntuacion
) {
}
