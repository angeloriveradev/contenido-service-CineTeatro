package com.cine_teatro.contenidoservice.dto.reparto;

import com.cine_teatro.contenidoservice.model.Reparto;

public final class RepartoMapper {

    private RepartoMapper() {
    }

    public static RepartoResponseDTO toResponse(Reparto reparto) {
        return new RepartoResponseDTO(reparto.getIdActor(), reparto.getNombreActor());
    }

    public static Reparto toEntity(RepartoRequestDTO request) {
        return Reparto.builder()
                .nombreActor(request.nombreActor())
                .build();
    }

    public static void updateEntity(Reparto reparto, RepartoRequestDTO request) {
        reparto.setNombreActor(request.nombreActor());
    }
}
