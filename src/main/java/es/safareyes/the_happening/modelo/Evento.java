package es.safareyes.the_happening.modelo;

import es.safareyes.the_happening.modelo.enums.EstadoEvento;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "evento")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Evento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String titulo;

    @Column(columnDefinition = "TEXT")
    private String descripcion;

    @Transient
    private String requisitos;

    @Column(name = "fecha_inicio", nullable = false)
    private LocalDateTime inicio;

    @Column(name = "fecha_fin", nullable = false)
    private LocalDateTime fin;

    @Column(name = "fecha_limite")
    private LocalDateTime fechaLimiteInscripcion;

    @Transient
    private Integer aforo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoEvento estado;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "categoria_id", nullable = false)
    private Categoria categoria;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lugar_id", nullable = false)
    private Lugar lugar;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_organizador_id", nullable = false)
    private Usuario organizador;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "curso_evento",
            joinColumns = @JoinColumn(name = "evento_id"),
            inverseJoinColumns = @JoinColumn(name = "curso_id")
    )
    @Builder.Default
    private Set<Curso> cursos = new HashSet<>();

    // ---------- RELACIONES INVERSAS (Colecciones asociadas) ----------

    @OneToMany(mappedBy = "evento", fetch = FetchType.LAZY)
    @Builder.Default
    private Set<Inscripcion> inscripciones = new HashSet<>();

    @OneToMany(mappedBy = "evento", fetch = FetchType.LAZY)
    @Builder.Default
    private Set<Publicacion> publicaciones = new HashSet<>();
}