package com.cine_teatro.contenidoservice.repository;

import com.cine_teatro.contenidoservice.model.Contenido;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ContenidoRepository extends JpaRepository<Contenido, Integer> {

    @EntityGraph(attributePaths = {"generos", "directores", "formatos", "repartos"})
    Optional<Contenido> findById(Integer id);

    @EntityGraph(attributePaths = {"generos", "directores", "formatos", "repartos"})
    List<Contenido> findByActivoTrueAndDestacadoTrue();
}
