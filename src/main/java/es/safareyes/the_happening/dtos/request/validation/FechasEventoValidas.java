package es.safareyes.the_happening.dtos.request.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

// Etiqueta personalizada que pide el profesor para validar las fechas del evento (regla RN-01)[cite: 8, 24]
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = FechasEventoValidator.class)
public @interface FechasEventoValidas {

    String message() default "La fecha de fin tiene que ser después del inicio, y la fecha límite antes o igual al inicio";

    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}