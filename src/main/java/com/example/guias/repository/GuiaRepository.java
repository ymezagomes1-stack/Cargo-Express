package com.example.guias.repository;

import com.example.guias.model.Guia;
import com.example.guias.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface GuiaRepository extends JpaRepository<Guia, Long> {
    // Consultas que excluyen los registros marcados como eliminados
    List<Guia> findByEstadoNot(String estado);
    List<Guia> findByUsuarioAndEstadoNot(Usuario usuario, String estado);
    List<Guia> findByRepartidorAsignadoAndEstadoNotIn(Usuario repartidor, List<String> estados);
}