package com.cine_teatro.contenidoservice.repository;

import com.cine_teatro.contenidoservice.model.Genero;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GeneroRepository extends JpaRepository<Genero, Integer> {

    boolean existsByNombre(String nombre);

    boolean existsByNombreAndIdGeneroNot(String nombre, Integer idGenero);
}
