package com.cine_teatro.contenidoservice.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.cine_teatro.contenidoservice.dto.valoracion.ValoracionRequestDTO;
import com.cine_teatro.contenidoservice.dto.valoracion.ValoracionResponseDTO;
import com.cine_teatro.contenidoservice.model.Contenido;
import com.cine_teatro.contenidoservice.model.Valoracion;
import com.cine_teatro.contenidoservice.repository.ContenidoRepository;
import com.cine_teatro.contenidoservice.repository.ValoracionRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ValoracionServiceImplTest {

    @Mock
    private ValoracionRepository valoracionRepository;

    @Mock
    private ContenidoRepository contenidoRepository;

    @InjectMocks
    private ValoracionServiceImpl valoracionService;

    @Test
    void crearAsociaContenidoExistente() {
        Contenido contenido = Contenido.builder().idContenido(7).titulo("Título").build();
        when(contenidoRepository.findById(7)).thenReturn(Optional.of(contenido));
        when(valoracionRepository.save(any(Valoracion.class))).thenAnswer(invocation -> {
            Valoracion valoracion = invocation.getArgument(0);
            valoracion.setIdValoracion(1);
            return valoracion;
        });

        ValoracionResponseDTO response = valoracionService.crear(
                new ValoracionRequestDTO(7, (short) 5));

        assertThat(response.idValoracion()).isEqualTo(1);
        assertThat(response.idContenido()).isEqualTo(7);
        assertThat(response.puntuacion()).isEqualTo((short) 5);
    }

    @Test
    void crearFallaSiElContenidoNoExiste() {
        when(contenidoRepository.findById(99)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> valoracionService.crear(
                new ValoracionRequestDTO(99, (short) 4)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("El contenido no existe");
        verify(valoracionRepository, never()).save(any());
    }

    @Test
    void crearFallaSiElContenidoEsNulo() {
        assertThatThrownBy(() -> valoracionService.crear(
                new ValoracionRequestDTO(null, (short) 4)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("El contenido es obligatorio");
        verify(valoracionRepository, never()).save(any());
    }

    @Test
    void actualizarRetornaVacioSiNoExiste() {
        when(valoracionRepository.findById(99)).thenReturn(Optional.empty());

        assertThat(valoracionService.actualizar(
                99, new ValoracionRequestDTO(7, (short) 4))).isEmpty();
    }

    @Test
    void eliminarRetornaFalsoSiNoExiste() {
        when(valoracionRepository.existsById(99)).thenReturn(false);

        assertThat(valoracionService.eliminar(99)).isFalse();
        verify(valoracionRepository, never()).deleteById(any());
    }

    @Test
    void eliminarBorraValoracionExistente() {
        when(valoracionRepository.existsById(1)).thenReturn(true);

        assertThat(valoracionService.eliminar(1)).isTrue();
        verify(valoracionRepository).deleteById(1);
    }
}
