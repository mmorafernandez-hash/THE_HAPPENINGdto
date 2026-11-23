package es.safareyes.the_happening.dtos.request.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

// Comprueba que las fechas del evento cumplan la regla RN-01[cite: 8, 24]
public class FechasEventoValidator implements ConstraintValidator<FechasEventoValidas, EventoCreateRequestDTO> {

    @Override
    public boolean isValid(EventoCreateRequestDTO dto, ConstraintValidatorContext context) {
        if (dto == null || dto.inicio() == null || dto.fin() == null) {
            return true;
        }

        // El evento tiene que acabar después de empezar[cite: 24]
        boolean finDespuesDeInicio = dto.fin().isAfter(dto.inicio());

        // La fecha límite para apuntarse tiene que ser antes o igual al inicio[cite: 24]
        boolean limiteValido = (dto.fechaLimiteInscripcion() == null)
                || !dto.fechaLimiteInscripcion().isAfter(dto.inicio());

        return finDespuesDeInicio && limiteValido;
    }
}