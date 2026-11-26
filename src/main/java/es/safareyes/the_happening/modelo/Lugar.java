package es.safareyes.the_happening.modelo;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "lugar")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Lugar {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 250)
    private String nombre;

    @Column(name = "aforo_max", nullable = false)
    private Integer aforoMaximo;
}