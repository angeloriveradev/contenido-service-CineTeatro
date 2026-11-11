package com.cine_teatro.contenidoservice.service.impl;

import com.cine_teatro.contenidoservice.dto.reparto.RepartoMapper;
import com.cine_teatro.contenidoservice.dto.reparto.RepartoRequestDTO;
import com.cine_teatro.contenidoservice.dto.reparto.RepartoResponseDTO;
import com.cine_teatro.contenidoservice.model.Reparto;
import com.cine_teatro.contenidoservice.repository.RepartoRepository;
import com.cine_teatro.contenidoservice.service.RepartoService;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RepartoServiceImpl implements RepartoService {

    private final RepartoRepository repartoRepository;

    public RepartoServiceImpl(RepartoRepository repartoRepository) {
        this.repartoRepository = repartoRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<RepartoResponseDTO> listar() {
        return repartoRepository.findAll().stream()
                .map(RepartoMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<RepartoResponseDTO> obtenerPorId(Integer id) {
        return repartoRepository.findById(id).map(RepartoMapper::toResponse);
    }

    @Override
    @Transactional
    public RepartoResponseDTO crear(RepartoRequestDTO request) {
        if (repartoRepository.existsByNombreActor(request.nombreActor())) {
            throw new IllegalArgumentException("Ya existe un actor con ese nombre");
        }
        Reparto reparto = RepartoMapper.toEntity(request);
        return RepartoMapper.toResponse(repartoRepository.save(reparto));
    }

    @Override
    @Transactional
    public Optional<RepartoResponseDTO> actualizar(Integer id, RepartoRequestDTO request) {
        return repartoRepository.findById(id)
                .map(reparto -> {
                    if (repartoRepository.existsByNombreActorAndIdActorNot(request.nombreActor(), id)) {
                        throw new IllegalArgumentException("Ya existe un actor con ese nombre");
                    }
                    RepartoMapper.updateEntity(reparto, request);
                    return RepartoMapper.toResponse(repartoRepository.save(reparto));
                });
    }

    @Override
    @Transactional
    public boolean eliminar(Integer id) {
        if (!repartoRepository.existsById(id)) {
            return false;
        }
        repartoRepository.deleteById(id);
        return true;
    }
}
