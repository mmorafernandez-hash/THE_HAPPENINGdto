package es.safareyes.the_happening.modelo;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "fotos_publicacion")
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
    @JoinColumn(name = "publicacion_id", nullable = false)
    private Publicacion publicacion;

    @Column(name = "clave_disco", nullable = false)
    private String claveDisco;

    @Column(name = "nombre_original")
    private String nombreOriginal;

    private String tipo;
    private Long tamano;
    private Integer orden;

    @Column(name = "creado_en", nullable = false)
    private LocalDateTime creadoEn;
}