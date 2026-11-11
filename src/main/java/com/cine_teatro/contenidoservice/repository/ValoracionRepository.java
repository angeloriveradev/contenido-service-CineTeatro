package com.cine_teatro.contenidoservice.repository;

import com.cine_teatro.contenidoservice.model.Valoracion;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ValoracionRepository extends JpaRepository<Valoracion, Integer> {
}
