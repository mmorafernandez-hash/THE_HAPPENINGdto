package es.safareyes.the_happening.controller;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/v1/informes")
public class InformeController {

    private final JdbcTemplate jdbcTemplate;

    public InformeController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public record ParticipacionFila(
            String categoria,
            String curso,
            Long totalInscripciones
    ) {
    }

    @GetMapping("/participacion")
    public ResponseEntity<List<ParticipacionFila>> participacion(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {

        StringBuilder query = new StringBuilder(
                "SELECT COALESCE(c.nombre, 'Sin categoria') AS categoria, " +
                        "COALESCE(cu.nombre, 'Sin curso') AS curso, " +
                        "COUNT(i.id) AS total_inscripciones " +
                        "FROM the_happening.evento e " +
                        "LEFT JOIN the_happening.categoria c ON c.id = e.categoria_id " +
                        "LEFT JOIN the_happening.inscripcion i ON i.evento_id = e.id " +
                        "LEFT JOIN the_happening.curso_usuario csu ON csu.usuario_id = i.usuario_id " +
                        "LEFT JOIN the_happening.curso cu ON cu.id = csu.curso_id " +
                        "WHERE 1=1"
        );

        if (desde != null) {
            LocalDateTime inicio = LocalDateTime.of(desde.getYear(), desde.getMonth(), desde.getDayOfMonth(), 0, 0, 0);
            query.append(" AND e.fecha_inicio >= '").append(inicio).append("'");
        }
        if (hasta != null) {
            LocalDateTime fin = LocalDateTime.of(hasta.getYear(), hasta.getMonth(), hasta.getDayOfMonth(), 23, 59, 59);
            query.append(" AND e.fecha_inicio <= '").append(fin).append("'");
        }

        query.append(" GROUP BY c.nombre, cu.nombre ORDER BY categoria, curso");

        List<ParticipacionFila> resultado = jdbcTemplate.query(
                query.toString(),
                (rs, rowNum) -> new ParticipacionFila(
                        rs.getString("categoria"),
                        rs.getString("curso"),
                        rs.getLong("total_inscripciones")
                )
        );

        return ResponseEntity.ok(resultado);
    }
}