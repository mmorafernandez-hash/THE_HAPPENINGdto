package es.safareyes.the_happening.modelo;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "foto")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Foto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_publicacion")
    private Publicacion publicacion;

    @Column(name = "foto", nullable = false)
    private String claveDisco;

    @Column(name = "nombre_original")
    private String nombreOriginal;

    @Column(name = "tipo")
    private String tipo;

    @Column(name = "tamano")
    private Long tamano;

    @Column(name = "orden")
    private Integer orden;

    @Column(name = "fecha_publicacion", nullable = false)
    private LocalDateTime creadoEn;
}