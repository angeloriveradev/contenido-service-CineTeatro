package com.cine_teatro.contenidoservice.service.impl;

import com.cine_teatro.contenidoservice.dto.formato.FormatoMapper;
import com.cine_teatro.contenidoservice.dto.formato.FormatoRequestDTO;
import com.cine_teatro.contenidoservice.dto.formato.FormatoResponseDTO;
import com.cine_teatro.contenidoservice.model.Formato;
import com.cine_teatro.contenidoservice.repository.FormatoRepository;
import com.cine_teatro.contenidoservice.service.FormatoService;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FormatoServiceImpl implements FormatoService {

    private final FormatoRepository formatoRepository;

    public FormatoServiceImpl(FormatoRepository formatoRepository) {
        this.formatoRepository = formatoRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<FormatoResponseDTO> listar() {
        return formatoRepository.findAll().stream()
                .map(FormatoMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<FormatoResponseDTO> obtenerPorId(Integer id) {
        return formatoRepository.findById(id).map(FormatoMapper::toResponse);
    }

    @Override
    @Transactional
    public FormatoResponseDTO crear(FormatoRequestDTO request) {
        if (formatoRepository.existsByTipoFormato(request.tipoFormato())) {
            throw new IllegalArgumentException("Ya existe un formato con ese tipo");
        }
        Formato formato = FormatoMapper.toEntity(request);
        return FormatoMapper.toResponse(formatoRepository.save(formato));
    }

    @Override
    @Transactional
    public Optional<FormatoResponseDTO> actualizar(Integer id, FormatoRequestDTO request) {
        return formatoRepository.findById(id)
                .map(formato -> {
                    if (formatoRepository.existsByTipoFormatoAndIdFormatoNot(request.tipoFormato(), id)) {
                        throw new IllegalArgumentException("Ya existe un formato con ese tipo");
                    }
                    FormatoMapper.updateEntity(formato, request);
                    return FormatoMapper.toResponse(formatoRepository.save(formato));
                });
    }

    @Override
    @Transactional
    public boolean eliminar(Integer id) {
        if (!formatoRepository.existsById(id)) {
            return false;
        }
        formatoRepository.deleteById(id);
        return true;
    }
}
