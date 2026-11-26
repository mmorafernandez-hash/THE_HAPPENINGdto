package es.safareyes.the_happening.modelo;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "notificacion")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Notificacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Transient
    private Usuario destinatario;

    @Transient
    private String tipo;

    @Column(nullable = false)
    private String mensaje;

    @Transient
    private String recurso;

    @Transient
    private Long recursoId;

    @Transient
    @Builder.Default
    private Boolean leida = false;

    @Column(name = "fecha", nullable = false)
    private LocalDateTime creadaEn;
}