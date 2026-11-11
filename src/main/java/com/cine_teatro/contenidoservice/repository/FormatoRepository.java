package com.cine_teatro.contenidoservice.repository;

import com.cine_teatro.contenidoservice.model.Formato;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FormatoRepository extends JpaRepository<Formato, Integer> {

    boolean existsByTipoFormato(String tipoFormato);

    boolean existsByTipoFormatoAndIdFormatoNot(String tipoFormato, Integer idFormato);
}
