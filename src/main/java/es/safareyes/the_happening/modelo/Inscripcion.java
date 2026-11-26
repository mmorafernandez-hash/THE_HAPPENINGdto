package es.safareyes.the_happening.modelo;

import es.safareyes.the_happening.modelo.enums.EstadoInscripcion;
import es.safareyes.the_happening.modelo.enums.TipoInscripcion;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "inscripcion", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"usuario_id", "evento_id"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Inscripcion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "evento_id", nullable = false)
    private Evento evento;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Transient
    private TipoInscripcion tipo;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false)
    private EstadoInscripcion estado;

    @Transient
    private Integer posicionEspera;

    @Transient
    @Builder.Default
    private Boolean asistio = false;

    @Column(name = "fecha", nullable = false)
    private LocalDateTime fechaInscripcion;
}