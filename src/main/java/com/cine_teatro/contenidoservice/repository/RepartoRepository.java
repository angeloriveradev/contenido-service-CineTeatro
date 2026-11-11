package com.cine_teatro.contenidoservice.repository;

import com.cine_teatro.contenidoservice.model.Reparto;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RepartoRepository extends JpaRepository<Reparto, Integer> {

    boolean existsByNombreActor(String nombreActor);

    boolean existsByNombreActorAndIdActorNot(String nombreActor, Integer idActor);
}
