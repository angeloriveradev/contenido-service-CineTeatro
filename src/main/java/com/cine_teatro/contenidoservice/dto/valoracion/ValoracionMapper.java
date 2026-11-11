package com.cine_teatro.contenidoservice.dto.valoracion;

import com.cine_teatro.contenidoservice.model.Contenido;
import com.cine_teatro.contenidoservice.model.Valoracion;

public final class ValoracionMapper {

    private ValoracionMapper() {
    }

    public static ValoracionResponseDTO toResponse(Valoracion valoracion) {
        return new ValoracionResponseDTO(
                valoracion.getIdValoracion(),
                valoracion.getContenido() != null ? valoracion.getContenido().getIdContenido() : null,
                valoracion.getPuntuacion());
    }

    public static Valoracion toEntity(ValoracionRequestDTO request, Contenido contenido) {
        return Valoracion.builder()
                .contenido(contenido)
                .puntuacion(request.puntuacion())
                .build();
    }

    public static void updateEntity(Valoracion valoracion, ValoracionRequestDTO request, Contenido contenido) {
        valoracion.setContenido(contenido);
        valoracion.setPuntuacion(request.puntuacion());
    }
}
