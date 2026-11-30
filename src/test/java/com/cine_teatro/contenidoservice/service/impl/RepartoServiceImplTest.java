package com.cine_teatro.contenidoservice.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.cine_teatro.contenidoservice.dto.reparto.RepartoRequestDTO;
import com.cine_teatro.contenidoservice.dto.reparto.RepartoResponseDTO;
import com.cine_teatro.contenidoservice.model.Reparto;
import com.cine_teatro.contenidoservice.repository.RepartoRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RepartoServiceImplTest {

    @Mock
    private RepartoRepository repartoRepository;

    @InjectMocks
    private RepartoServiceImpl repartoService;

    @Test
    void listarRetornaTodoElReparto() {
        when(repartoRepository.findAll()).thenReturn(List.of(
                Reparto.builder().idActor(1).nombreActor("actor test").build(),
                Reparto.builder().idActor(2).nombreActor("otro actor").build()));

        List<RepartoResponseDTO> response = repartoService.listar();

        assertThat(response).hasSize(2);
        assertThat(response.get(0).nombreActor()).isEqualTo("actor test");
    }

    @Test
    void obtenerPorIdRetornaActorCuandoExiste() {
        when(repartoRepository.findById(1))
                .thenReturn(Optional.of(Reparto.builder().idActor(1).nombreActor("actor test").build()));

        Optional<RepartoResponseDTO> response = repartoService.obtenerPorId(1);

        assertThat(response).isPresent();
        assertThat(response.get().nombreActor()).isEqualTo("actor test");
    }

    @Test
    void obtenerPorIdRetornaVacioCuandoNoExiste() {
        when(repartoRepository.findById(999)).thenReturn(Optional.empty());

        assertThat(repartoService.obtenerPorId(999)).isEmpty();
    }

    @Test
    void crearGuardaActorNuevo() {
        when(repartoRepository.existsByNombreActor("Luis")).thenReturn(false);
        when(repartoRepository.save(any(Reparto.class))).thenAnswer(invocation -> {
            Reparto reparto = invocation.getArgument(0);
            reparto.setIdActor(1);
            return reparto;
        });

        RepartoResponseDTO response = repartoService.crear(new RepartoRequestDTO("Luis"));

        assertThat(response.idActor()).isEqualTo(1);
        assertThat(response.nombreActor()).isEqualTo("Luis");
    }

    @Test
    void crearFallaSiElActorYaExiste() {
        when(repartoRepository.existsByNombreActor("Luis")).thenReturn(true);

        assertThatThrownBy(() -> repartoService.crear(new RepartoRequestDTO("Luis")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Ya existe un actor con ese nombre");
        verify(repartoRepository, never()).save(any());
    }

    @Test
    void actualizarRetornaVacioSiNoExiste() {
        when(repartoRepository.findById(99)).thenReturn(Optional.empty());

        assertThat(repartoService.actualizar(99, new RepartoRequestDTO("Luis"))).isEmpty();
    }

    @Test
    void actualizarFallaSiElActorYaExiste() {
        Reparto existente = Reparto.builder().idActor(1).nombreActor("Luis").build();
        when(repartoRepository.findById(1)).thenReturn(Optional.of(existente));
        when(repartoRepository.existsByNombreActorAndIdActorNot("Ana", 1)).thenReturn(true);

        assertThatThrownBy(() -> repartoService.actualizar(1, new RepartoRequestDTO("Ana")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Ya existe un actor con ese nombre");
        verify(repartoRepository, never()).save(any());
    }

    @Test
    void actualizarModificaActorExistente() {
        Reparto existente = Reparto.builder().idActor(1).nombreActor("actor test").build();
        when(repartoRepository.findById(1)).thenReturn(Optional.of(existente));
        when(repartoRepository.existsByNombreActorAndIdActorNot("otro actor", 1)).thenReturn(false);
        when(repartoRepository.save(existente)).thenReturn(existente);

        RepartoResponseDTO response = repartoService
                .actualizar(1, new RepartoRequestDTO("otro actor"))
                .orElseThrow();

        // El actor se actualiza con el nuevo nombre y se devuelve mapeado
        assertThat(response.idActor()).isEqualTo(1);
        assertThat(response.nombreActor()).isEqualTo("otro actor");
    }

    @Test
    void eliminarRetornaFalsoSiNoExiste() {
        when(repartoRepository.existsById(99)).thenReturn(false);

        assertThat(repartoService.eliminar(99)).isFalse();
        verify(repartoRepository, never()).deleteById(any());
    }

    @Test
    void eliminarBorraActorExistente() {
        when(repartoRepository.existsById(1)).thenReturn(true);

        assertThat(repartoService.eliminar(1)).isTrue();
        verify(repartoRepository).deleteById(1);
    }
}
