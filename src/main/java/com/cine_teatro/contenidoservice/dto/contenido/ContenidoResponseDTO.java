package com.cine_teatro.contenidoservice.dto.contenido;

import com.cine_teatro.contenidoservice.dto.director.DirectorResponseDTO;
import com.cine_teatro.contenidoservice.dto.formato.FormatoResponseDTO;
import com.cine_teatro.contenidoservice.dto.genero.GeneroResponseDTO;
import com.cine_teatro.contenidoservice.dto.reparto.RepartoResponseDTO;
import java.util.Set;

public record ContenidoResponseDTO(
        Integer idContenido,
        String titulo,
        String tipoContenido,
        Short duracionMinutos,
        Short clasificacionEdad,
        String sinopsis,
        String posterUrl,
        Boolean activo,
        Set<GeneroResponseDTO> generos,
        Set<DirectorResponseDTO> directores,
        Set<FormatoResponseDTO> formatos,
        Set<RepartoResponseDTO> repartos
) {
}
