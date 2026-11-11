package com.cine_teatro.contenidoservice.service;

import com.cine_teatro.contenidoservice.dto.valoracion.ValoracionRequestDTO;
import com.cine_teatro.contenidoservice.dto.valoracion.ValoracionResponseDTO;
import java.util.List;
import java.util.Optional;

public interface ValoracionService {

    List<ValoracionResponseDTO> listar();

    Optional<ValoracionResponseDTO> obtenerPorId(Integer id);

    ValoracionResponseDTO crear(ValoracionRequestDTO request);

    Optional<ValoracionResponseDTO> actualizar(Integer id, ValoracionRequestDTO request);

    boolean eliminar(Integer id);
}
