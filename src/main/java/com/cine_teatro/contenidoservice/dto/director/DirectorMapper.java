package com.cine_teatro.contenidoservice.dto.director;

import com.cine_teatro.contenidoservice.model.Director;

public final class DirectorMapper {

    private DirectorMapper() {
    }

    public static DirectorResponseDTO toResponse(Director director) {
        return new DirectorResponseDTO(director.getIdDirector(), director.getNombre());
    }

    public static Director toEntity(DirectorRequestDTO request) {
        return Director.builder()
                .nombre(request.nombre())
                .build();
    }

    public static void updateEntity(Director director, DirectorRequestDTO request) {
        director.setNombre(request.nombre());
    }
}
