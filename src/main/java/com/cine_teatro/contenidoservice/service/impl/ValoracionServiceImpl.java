package com.cine_teatro.contenidoservice.service.impl;

import com.cine_teatro.contenidoservice.dto.valoracion.ValoracionMapper;
import com.cine_teatro.contenidoservice.dto.valoracion.ValoracionRequestDTO;
import com.cine_teatro.contenidoservice.dto.valoracion.ValoracionResponseDTO;
import com.cine_teatro.contenidoservice.model.Contenido;
import com.cine_teatro.contenidoservice.model.Valoracion;
import com.cine_teatro.contenidoservice.repository.ContenidoRepository;
import com.cine_teatro.contenidoservice.repository.ValoracionRepository;
import com.cine_teatro.contenidoservice.service.ValoracionService;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ValoracionServiceImpl implements ValoracionService {

    private final ValoracionRepository valoracionRepository;
    private final ContenidoRepository contenidoRepository;

    public ValoracionServiceImpl(
            ValoracionRepository valoracionRepository,
            ContenidoRepository contenidoRepository) {
        this.valoracionRepository = valoracionRepository;
        this.contenidoRepository = contenidoRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ValoracionResponseDTO> listar() {
        return valoracionRepository.findAll().stream()
                .map(ValoracionMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ValoracionResponseDTO> obtenerPorId(Integer id) {
        return valoracionRepository.findById(id).map(ValoracionMapper::toResponse);
    }

    @Override
    @Transactional
    public ValoracionResponseDTO crear(ValoracionRequestDTO request) {
        Contenido contenido = resolverContenido(request.idContenido());
        Valoracion valoracion = ValoracionMapper.toEntity(request, contenido);
        return ValoracionMapper.toResponse(valoracionRepository.save(valoracion));
    }

    @Override
    @Transactional
    public Optional<ValoracionResponseDTO> actualizar(Integer id, ValoracionRequestDTO request) {
        return valoracionRepository.findById(id)
                .map(valoracion -> {
                    Contenido contenido = resolverContenido(request.idContenido());
                    ValoracionMapper.updateEntity(valoracion, request, contenido);
                    return ValoracionMapper.toResponse(valoracionRepository.save(valoracion));
                });
    }

    @Override
    @Transactional
    public boolean eliminar(Integer id) {
        if (!valoracionRepository.existsById(id)) {
            return false;
        }
        valoracionRepository.deleteById(id);
        return true;
    }

    private Contenido resolverContenido(Integer idContenido) {
        if (idContenido == null) {
            throw new IllegalArgumentException("El contenido es obligatorio");
        }
        return contenidoRepository.findById(idContenido)
                .orElseThrow(() -> new IllegalArgumentException("El contenido no existe"));
    }
}
