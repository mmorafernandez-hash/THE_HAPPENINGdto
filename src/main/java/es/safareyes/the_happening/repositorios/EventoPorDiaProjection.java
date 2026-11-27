package es.safareyes.the_happening.repositorios;

import java.time.LocalDate;

public interface EventoPorDiaProjection {
    LocalDate getDia();
    Long getTotal();
}