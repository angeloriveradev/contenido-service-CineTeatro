package com.cine_teatro.contenidoservice.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.cine_teatro.contenidoservice.dto.formato.FormatoRequestDTO;
import com.cine_teatro.contenidoservice.dto.formato.FormatoResponseDTO;
import com.cine_teatro.contenidoservice.model.Formato;
import com.cine_teatro.contenidoservice.repository.FormatoRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class FormatoServiceImplTest {

    @Mock
    private FormatoRepository formatoRepository;

    @InjectMocks
    private FormatoServiceImpl formatoService;

    @Test
    void listarRetornaTodosLosFormatos() {
        when(formatoRepository.findAll()).thenReturn(List.of(
                Formato.builder().idFormato(1).tipoFormato("2D").build(),
                Formato.builder().idFormato(2).tipoFormato("IMAX").build()));

        List<FormatoResponseDTO> response = formatoService.listar();

        assertThat(response).hasSize(2);
        assertThat(response.get(1).tipoFormato()).isEqualTo("IMAX");
    }

    @Test
    void obtenerPorIdRetornaFormatoCuandoExiste() {
        when(formatoRepository.findById(1))
                .thenReturn(Optional.of(Formato.builder().idFormato(1).tipoFormato("2D").build()));

        Optional<FormatoResponseDTO> response = formatoService.obtenerPorId(1);

        assertThat(response).isPresent();
        assertThat(response.get().tipoFormato()).isEqualTo("2D");
    }

    @Test
    void obtenerPorIdRetornaVacioCuandoNoExiste() {
        when(formatoRepository.findById(999)).thenReturn(Optional.empty());

        assertThat(formatoService.obtenerPorId(999)).isEmpty();
    }

    @Test
    void crearGuardaFormatoNuevo() {
        when(formatoRepository.existsByTipoFormato("2D")).thenReturn(false);
        when(formatoRepository.save(any(Formato.class))).thenAnswer(invocation -> {
            Formato formato = invocation.getArgument(0);
            formato.setIdFormato(1);
            return formato;
        });

        FormatoResponseDTO response = formatoService.crear(new FormatoRequestDTO("2D"));

        assertThat(response.idFormato()).isEqualTo(1);
        assertThat(response.tipoFormato()).isEqualTo("2D");
    }

    @Test
    void crearFallaSiElTipoYaExiste() {
        when(formatoRepository.existsByTipoFormato("2D")).thenReturn(true);

        assertThatThrownBy(() -> formatoService.crear(new FormatoRequestDTO("2D")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Ya existe un formato con ese tipo");
        verify(formatoRepository, never()).save(any());
    }

    @Test
    void actualizarRetornaVacioSiNoExiste() {
        when(formatoRepository.findById(99)).thenReturn(Optional.empty());

        assertThat(formatoService.actualizar(99, new FormatoRequestDTO("3D"))).isEmpty();
    }

    @Test
    void actualizarFallaSiElTipoYaExiste() {
        Formato existente = Formato.builder().idFormato(1).tipoFormato("2D").build();
        when(formatoRepository.findById(1)).thenReturn(Optional.of(existente));
        when(formatoRepository.existsByTipoFormatoAndIdFormatoNot("3D", 1)).thenReturn(true);

        assertThatThrownBy(() -> formatoService.actualizar(1, new FormatoRequestDTO("3D")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Ya existe un formato con ese tipo");
        verify(formatoRepository, never()).save(any());
    }

    @Test
    void actualizarModificaFormatoExistente() {
        Formato existente = Formato.builder().idFormato(1).tipoFormato("2D").build();
        when(formatoRepository.findById(1)).thenReturn(Optional.of(existente));
        when(formatoRepository.existsByTipoFormatoAndIdFormatoNot("IMAX", 1)).thenReturn(false);
        when(formatoRepository.save(existente)).thenReturn(existente);

        FormatoResponseDTO response = formatoService
                .actualizar(1, new FormatoRequestDTO("IMAX"))
                .orElseThrow();

        // El formato se actualiza con el nuevo tipo y se devuelve mapeado
        assertThat(response.idFormato()).isEqualTo(1);
        assertThat(response.tipoFormato()).isEqualTo("IMAX");
    }

    @Test
    void eliminarRetornaFalsoSiNoExiste() {
        when(formatoRepository.existsById(99)).thenReturn(false);

        assertThat(formatoService.eliminar(99)).isFalse();
        verify(formatoRepository, never()).deleteById(any());
    }

    @Test
    void eliminarBorraFormatoExistente() {
        when(formatoRepository.existsById(1)).thenReturn(true);

        assertThat(formatoService.eliminar(1)).isTrue();
        verify(formatoRepository).deleteById(1);
    }
}
