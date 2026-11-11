package com.cine_teatro.contenidoservice.repository;

import com.cine_teatro.contenidoservice.model.Director;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DirectorRepository extends JpaRepository<Director, Integer> {

    boolean existsByNombre(String nombre);

    boolean existsByNombreAndIdDirectorNot(String nombre, Integer idDirector);
}
