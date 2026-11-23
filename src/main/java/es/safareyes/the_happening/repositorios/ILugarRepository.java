package es.safareyes.the_happening.repositorios;

import es.safareyes.the_happening.modelo.Lugar;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ILugarRepository extends JpaRepository<Lugar, Long> {

    // ==========================================
    // Q1: CONSULTA DERIVADA
    // ==========================================

    // Búsqueda de lugar por nombre exacto ignorando mayúsculas/minúsculas para validaciones de unicidad
    Optional<Lugar> findByNombreIgnoreCase(String nombre);
}