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

import com.cine_teatro.contenidoservice.dto.director.DirectorRequestDTO;
import com.cine_teatro.contenidoservice.dto.director.DirectorResponseDTO;
import com.cine_teatro.contenidoservice.exception.GlobalExceptionHandler;
import com.cine_teatro.contenidoservice.service.DirectorService;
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

// Tests del controlador de directores con MockMvc (códigos de estado y validaciones).
@ExtendWith(MockitoExtension.class)
class DirectorControllerTest {

    @Mock
    private DirectorService directorService;

    @InjectMocks
    private DirectorController directorController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(directorController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    private DirectorResponseDTO respuestaDePrueba() {
        return new DirectorResponseDTO(1, "director test");
    }

    // Cuerpos JSON literales (sin depender de Jackson en los tests)
    private static final String JSON_DIRECTOR = """
            { "nombre": "director test" }""";

    private static final String JSON_INVALIDO = """
            { "nombre": "  " }""";

    @Test
    void listarDevuelve200ConLaLista() throws Exception {
        when(directorService.listar()).thenReturn(List.of(respuestaDePrueba()));

        mockMvc.perform(get("/api/v1/directores"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].idDirector").value(1))
                .andExpect(jsonPath("$[0].nombre").value("director test"));
    }

    @Test
    void obtenerPorIdDevuelve200CuandoExiste() throws Exception {
        when(directorService.obtenerPorId(1)).thenReturn(Optional.of(respuestaDePrueba()));

        mockMvc.perform(get("/api/v1/directores/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("director test"));
    }

    @Test
    void obtenerPorIdDevuelve404CuandoNoExiste() throws Exception {
        when(directorService.obtenerPorId(999)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/v1/directores/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void crearDevuelve201() throws Exception {
        when(directorService.crear(any(DirectorRequestDTO.class))).thenReturn(respuestaDePrueba());

        mockMvc.perform(post("/api/v1/directores")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON_DIRECTOR))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idDirector").value(1));

        verify(directorService).crear(any(DirectorRequestDTO.class));
    }

    @Test
    void crearDevuelve400ConNombreEnBlanco() throws Exception {
        mockMvc.perform(post("/api/v1/directores")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON_INVALIDO))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Error de validación"));
    }

    @Test
    void actualizarDevuelve200CuandoExiste() throws Exception {
        when(directorService.actualizar(any(), any(DirectorRequestDTO.class)))
                .thenReturn(Optional.of(respuestaDePrueba()));

        mockMvc.perform(put("/api/v1/directores/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON_DIRECTOR))
                .andExpect(status().isOk());
    }

    @Test
    void actualizarDevuelve404CuandoNoExiste() throws Exception {
        when(directorService.actualizar(any(), any(DirectorRequestDTO.class)))
                .thenReturn(Optional.empty());

        mockMvc.perform(put("/api/v1/directores/999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON_DIRECTOR))
                .andExpect(status().isNotFound());
    }

    @Test
    void eliminarDevuelve204CuandoExiste() throws Exception {
        when(directorService.eliminar(1)).thenReturn(true);

        mockMvc.perform(delete("/api/v1/directores/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void eliminarDevuelve404CuandoNoExiste() throws Exception {
        when(directorService.eliminar(999)).thenReturn(false);

        mockMvc.perform(delete("/api/v1/directores/999"))
                .andExpect(status().isNotFound());
    }
}
