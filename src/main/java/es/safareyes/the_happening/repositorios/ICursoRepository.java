package es.safareyes.the_happening.repositorios;

import es.safareyes.the_happening.modelo.Curso;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ICursoRepository extends JpaRepository<Curso, Long> {

    // Búsqueda de curso por nombre ignorando mayúsculas/minúsculas
    Optional<Curso> findByNombreIgnoreCase(String nombre);
}