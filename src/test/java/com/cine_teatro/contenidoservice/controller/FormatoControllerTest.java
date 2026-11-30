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

import com.cine_teatro.contenidoservice.dto.formato.FormatoRequestDTO;
import com.cine_teatro.contenidoservice.dto.formato.FormatoResponseDTO;
import com.cine_teatro.contenidoservice.exception.GlobalExceptionHandler;
import com.cine_teatro.contenidoservice.service.FormatoService;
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

// Tests del controlador de formatos con MockMvc (códigos de estado y validaciones).
@ExtendWith(MockitoExtension.class)
class FormatoControllerTest {

    @Mock
    private FormatoService formatoService;

    @InjectMocks
    private FormatoController formatoController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(formatoController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    private FormatoResponseDTO respuestaDePrueba() {
        return new FormatoResponseDTO(1, "2D");
    }

    // Cuerpos JSON literales (sin depender de Jackson en los tests)
    private static final String JSON_FORMATO = """
            { "tipoFormato": "2D" }""";

    private static final String JSON_INVALIDO = """
            { "tipoFormato": "  " }""";

    @Test
    void listarDevuelve200ConLaLista() throws Exception {
        when(formatoService.listar()).thenReturn(List.of(respuestaDePrueba()));

        mockMvc.perform(get("/api/v1/formatos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].idFormato").value(1))
                .andExpect(jsonPath("$[0].tipoFormato").value("2D"));
    }

    @Test
    void obtenerPorIdDevuelve200CuandoExiste() throws Exception {
        when(formatoService.obtenerPorId(1)).thenReturn(Optional.of(respuestaDePrueba()));

        mockMvc.perform(get("/api/v1/formatos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tipoFormato").value("2D"));
    }

    @Test
    void obtenerPorIdDevuelve404CuandoNoExiste() throws Exception {
        when(formatoService.obtenerPorId(999)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/v1/formatos/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void crearDevuelve201() throws Exception {
        when(formatoService.crear(any(FormatoRequestDTO.class))).thenReturn(respuestaDePrueba());

        mockMvc.perform(post("/api/v1/formatos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON_FORMATO))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idFormato").value(1));

        verify(formatoService).crear(any(FormatoRequestDTO.class));
    }

    @Test
    void crearDevuelve400ConTipoEnBlanco() throws Exception {
        mockMvc.perform(post("/api/v1/formatos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON_INVALIDO))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Error de validación"));
    }

    @Test
    void actualizarDevuelve200CuandoExiste() throws Exception {
        when(formatoService.actualizar(any(), any(FormatoRequestDTO.class)))
                .thenReturn(Optional.of(respuestaDePrueba()));

        mockMvc.perform(put("/api/v1/formatos/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON_FORMATO))
                .andExpect(status().isOk());
    }

    @Test
    void actualizarDevuelve404CuandoNoExiste() throws Exception {
        when(formatoService.actualizar(any(), any(FormatoRequestDTO.class)))
                .thenReturn(Optional.empty());

        mockMvc.perform(put("/api/v1/formatos/999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON_FORMATO))
                .andExpect(status().isNotFound());
    }

    @Test
    void eliminarDevuelve204CuandoExiste() throws Exception {
        when(formatoService.eliminar(1)).thenReturn(true);

        mockMvc.perform(delete("/api/v1/formatos/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void eliminarDevuelve404CuandoNoExiste() throws Exception {
        when(formatoService.eliminar(999)).thenReturn(false);

        mockMvc.perform(delete("/api/v1/formatos/999"))
                .andExpect(status().isNotFound());
    }
}
