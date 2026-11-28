package cl.duoc.captacion.eventos.dto;

import cl.duoc.captacion.eventos.entity.EstadoEvento;
import cl.duoc.captacion.eventos.entity.TipoEvento;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/** Datos que envía el cliente para crear o actualizar un evento. Si no se indica estado, queda PLANIFICADO. */
public record EventoRequest(
        @NotBlank(message = "no puede estar vacío")
        @Size(max = 120, message = "máximo 120 caracteres")
        String nombre,

        @NotBlank(message = "no puede estar vacío")
        @Size(max = 120, message = "máximo 120 caracteres")
        String establecimiento,

        @NotBlank(message = "no puede estar vacío")
        @Size(max = 60, message = "máximo 60 caracteres")
        String comuna,

        @NotNull(message = "es obligatoria")
        LocalDate fecha,

        @NotNull(message = "es obligatorio (FERIA, COLEGIO u OTRO)")
        TipoEvento tipo,

        EstadoEvento estado
) {
}
