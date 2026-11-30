package com.cine_teatro.contenidoservice.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.cine_teatro.contenidoservice.dto.reparto.RepartoRequestDTO;
import com.cine_teatro.contenidoservice.dto.reparto.RepartoResponseDTO;
import com.cine_teatro.contenidoservice.exception.GlobalExceptionHandler;
import com.cine_teatro.contenidoservice.service.RepartoService;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

// Tests del controlador de reparto con MockMvc (códigos de estado y validaciones).
@ExtendWith(MockitoExtension.class)
class RepartoControllerTest {

    @Mock
    private RepartoService repartoService;

    @InjectMocks
    private RepartoController repartoController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(repartoController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    private RepartoResponseDTO respuestaDePrueba() {
        return new RepartoResponseDTO(1, "actor test");
    }

    // Cuerpos JSON literales (sin depender de Jackson en los tests)
    private static final String JSON_REPARTO = """
            { "nombreActor": "actor test" }""";

    private static final String JSON_INVALIDO = """
            { "nombreActor": " " }""";

    @Test
    void listarDevuelve200ConLaLista() throws Exception {
        when(repartoService.listar()).thenReturn(List.of(respuestaDePrueba()));

        mockMvc.perform(get("/api/v1/repartos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].idActor").value(1))
                .andExpect(jsonPath("$[0].nombreActor").value("actor test"));
    }

    @Test
    void obtenerPorIdDevuelve200CuandoExiste() throws Exception {
        when(repartoService.obtenerPorId(1)).thenReturn(Optional.of(respuestaDePrueba()));

        mockMvc.perform(get("/api/v1/repartos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombreActor").value("actor test"));
    }

    @Test
    void obtenerPorIdDevuelve404CuandoNoExiste() throws Exception {
        when(repartoService.obtenerPorId(999)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/v1/repartos/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void crearDevuelve201() throws Exception {
        when(repartoService.crear(any(RepartoRequestDTO.class))).thenReturn(respuestaDePrueba());

        mockMvc.perform(post("/api/v1/repartos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON_REPARTO))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idActor").value(1));

        verify(repartoService).crear(any(RepartoRequestDTO.class));
    }

    @Test
    void crearDevuelve400ConNombreEnBlanco() throws Exception {
        mockMvc.perform(post("/api/v1/repartos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON_INVALIDO))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Error de validación"));
    }

    @Test
    void actualizarDevuelve200CuandoExiste() throws Exception {
        when(repartoService.actualizar(any(), any(RepartoRequestDTO.class)))
                .thenReturn(Optional.of(respuestaDePrueba()));

        mockMvc.perform(put("/api/v1/repartos/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON_REPARTO))
                .andExpect(status().isOk());
    }

    @Test
    void actualizarDevuelve404CuandoNoExiste() throws Exception {
        when(repartoService.actualizar(any(), any(RepartoRequestDTO.class)))
                .thenReturn(Optional.empty());

        mockMvc.perform(put("/api/v1/repartos/999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON_REPARTO))
                .andExpect(status().isNotFound());
    }

    @Test
    void eliminarDevuelve204CuandoExiste() throws Exception {
        when(repartoService.eliminar(1)).thenReturn(true);

        mockMvc.perform(delete("/api/v1/repartos/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void eliminarDevuelve404CuandoNoExiste() throws Exception {
        when(repartoService.eliminar(999)).thenReturn(false);

        mockMvc.perform(delete("/api/v1/repartos/999"))
                .andExpect(status().isNotFound());
    }
}
