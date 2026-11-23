package es.safareyes.the_happening.modelo;

import jakarta.persistence.*;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "cursos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Curso {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String nombre; // Ej: "2º Bachillerato"

    private String promocion; // Opcional (ej: "2025/2026")

    // Un curso tiene muchos usuarios (estudiantes)
    @OneToMany(mappedBy = "curso", fetch = FetchType.LAZY)
    @Builder.Default
    private Set<Usuario> usuarios = new HashSet<>();

    // Lado inverso de la relación N:M con Eventos
    @ManyToMany(mappedBy = "cursos", fetch = FetchType.LAZY)
    @Builder.Default
    private Set<Evento> eventos = new HashSet<>();
}