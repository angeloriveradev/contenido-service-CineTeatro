package com.cine_teatro.contenidoservice.dto.genero;

import com.cine_teatro.contenidoservice.model.Genero;

public final class GeneroMapper {

    private GeneroMapper() {
    }

    public static GeneroResponseDTO toResponse(Genero genero) {
        return new GeneroResponseDTO(genero.getIdGenero(), genero.getNombre());
    }

    public static Genero toEntity(GeneroRequestDTO request) {
        return Genero.builder()
                .nombre(request.nombre())
                .build();
    }

    public static void updateEntity(Genero genero, GeneroRequestDTO request) {
        genero.setNombre(request.nombre());
    }
}
