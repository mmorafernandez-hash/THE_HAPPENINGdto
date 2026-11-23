package es.safareyes.the_happening.repositorios;

import es.safareyes.the_happening.modelo.Foto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IFotoRepository extends JpaRepository<Foto, Long> {

    // Buscar las fotos pertenecientes a una publicación ordenadas de forma ascendente
    List<Foto> findByPublicacionIdOrderByOrdenAsc(Long publicacionId);

    // Buscar todas las fotos de una publicación
    List<Foto> findByPublicacionId(Long publicacionId);
}