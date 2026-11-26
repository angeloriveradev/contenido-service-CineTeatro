package com.cine_teatro.contenidoservice.dto.contenido;

import com.cine_teatro.contenidoservice.dto.director.DirectorMapper;
import com.cine_teatro.contenidoservice.dto.formato.FormatoMapper;
import com.cine_teatro.contenidoservice.dto.genero.GeneroMapper;
import com.cine_teatro.contenidoservice.dto.reparto.RepartoMapper;
import com.cine_teatro.contenidoservice.model.Contenido;
import java.util.stream.Collectors;

public final class ContenidoMapper {

    private ContenidoMapper() {
    }

    public static ContenidoResponseDTO toResponse(Contenido contenido) {
        return new ContenidoResponseDTO(
                contenido.getIdContenido(),
                contenido.getTitulo(),
                contenido.getTipoContenido(),
                contenido.getDuracionMinutos(),
                contenido.getClasificacionEdad(),
                contenido.getSinopsis(),
                contenido.getPosterUrl(),
                contenido.getActivo(),
                contenido.getDestacado(),
                contenido.getValoracion(),
                contenido.getGeneros().stream()
                        .map(GeneroMapper::toResponse)
                        .collect(Collectors.toSet()),
                contenido.getDirectores().stream()
                        .map(DirectorMapper::toResponse)
                        .collect(Collectors.toSet()),
                contenido.getFormatos().stream()
                        .map(FormatoMapper::toResponse)
                        .collect(Collectors.toSet()),
                contenido.getRepartos().stream()
                        .map(RepartoMapper::toResponse)
                        .collect(Collectors.toSet()));
    }

    public static Contenido toEntity(ContenidoRequestDTO request) {
        return Contenido.builder()
                .titulo(request.titulo())
                .tipoContenido(request.tipoContenido())
                .duracionMinutos(request.duracionMinutos())
                .clasificacionEdad(request.clasificacionEdad())
                .sinopsis(request.sinopsis())
                .posterUrl(request.posterUrl())
                .valoracion(request.valoracion())
                .build();
    }

    public static void updateEntity(Contenido contenido, ContenidoRequestDTO request) {
        contenido.setTitulo(request.titulo());
        contenido.setTipoContenido(request.tipoContenido());
        contenido.setDuracionMinutos(request.duracionMinutos());
        contenido.setClasificacionEdad(request.clasificacionEdad());
        contenido.setSinopsis(request.sinopsis());
        contenido.setPosterUrl(request.posterUrl());
        contenido.setValoracion(request.valoracion());
    }
}
