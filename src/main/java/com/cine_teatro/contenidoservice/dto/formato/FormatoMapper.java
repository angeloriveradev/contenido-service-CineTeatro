package com.cine_teatro.contenidoservice.dto.formato;

import com.cine_teatro.contenidoservice.model.Formato;

public final class FormatoMapper {

    private FormatoMapper() {
    }

    public static FormatoResponseDTO toResponse(Formato formato) {
        return new FormatoResponseDTO(formato.getIdFormato(), formato.getTipoFormato());
    }

    public static Formato toEntity(FormatoRequestDTO request) {
        return Formato.builder()
                .tipoFormato(request.tipoFormato())
                .build();
    }

    public static void updateEntity(Formato formato, FormatoRequestDTO request) {
        formato.setTipoFormato(request.tipoFormato());
    }
}
