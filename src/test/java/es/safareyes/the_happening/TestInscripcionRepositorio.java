package es.safareyes.the_happening;

import es.safareyes.the_happening.modelo.Inscripcion;
import es.safareyes.the_happening.modelo.enums.EstadoInscripcion;
import es.safareyes.the_happening.repositorios.IInscripcionRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class TestInscripcionRepositorio {

    @Autowired
    private IInscripcionRepository inscripcionRepository;

    @Test
    void encuentraTodasLasInscripciones() {
        List<Inscripcion> inscripciones = inscripcionRepository.findAll();
        assertNotNull(inscripciones);
    }

    @Test
    void cuentaInscripcionesConfirmadas() {
        long total = inscripcionRepository.countByEventoIdAndEstado(1L, EstadoInscripcion.CON_PLAZA);
        assertTrue(total >= 0);
    }

    @Test // Q1 Derivados
    void derivadoUsuarioYEvento() {
        var resultado = inscripcionRepository.findByUsuarioIdAndEventoId(1L, 1L);
        System.out.println(">>> Q1 inscripción usuario 1 / evento 1: "
                + resultado.map(i -> i.getId() + " | " + i.getEstado()).orElse("no existe"));
        assertNotNull(resultado);
    }

    @Test // Q1 Derivados
    void derivadoPrimeroEnEspera() {
        var resultado = inscripcionRepository.findFirstByEventoIdAndEstadoOrderByFechaInscripcionAsc(
                1L, EstadoInscripcion.EN_ESPERA);
        System.out.println(">>> Q1 primero en espera del evento 1: "
                + resultado.map(i -> i.getId() + " | " + i.getFechaInscripcion()).orElse("nadie en espera"));
        assertNotNull(resultado);
    }

    @Test // Q2 JPQL
    void jpqlInscritosPorTipo() {
        System.out.println(">>> Q2 inscritos del evento 1 por tipo:");
        inscripcionRepository.contarInscritosPorTipo(1L)
                .forEach(f -> System.out.println("   estado: " + f.getEstado() + " | total: " + f.getTotal()));
    }

    @Test // Q6 Paginación
    void paginacionInscripciones() {
        Page<Inscripcion> pagina = inscripcionRepository.findByEventoId(1L, PageRequest.of(0, 5));
        System.out.println(">>> Q6 inscripciones del evento 1, total: " + pagina.getTotalElements());
        pagina.getContent().forEach(i -> System.out.println("   " + i.getId() + " | " + i.getEstado()));
        assertNotNull(pagina);
    }
}