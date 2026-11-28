package cl.duoc.captacion.prospectos.dto;

import cl.duoc.captacion.prospectos.util.RutValidator;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

/**
 * Datos de un cupón enviados por la app.
 * {@code id} es opcional en POST (si no viene, lo genera el servidor) y obligatorio en /batch.
 * {@code fechaCaptura} es opcional: si no viene, se usa la hora del servidor.
 */
public record ProspectoRequest(
        @Pattern(regexp = "^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$",
                message = "debe ser un UUID válido")
        String id,

        @NotBlank(message = "no puede estar vacío")
        @Pattern(regexp = RutValidator.PATRON, message = "formato esperado: 12345678-9")
        String rut,

        @NotBlank(message = "no puede estar vacío")
        @Size(max = 50, message = "máximo 50 caracteres")
        String nombre,

        @NotBlank(message = "no puede estar vacío")
        @Size(max = 50, message = "máximo 50 caracteres")
        String apellidoPaterno,

        @Size(max = 50, message = "máximo 50 caracteres")
        String apellidoMaterno,

        @NotNull(message = "es obligatoria")
        @Past(message = "debe ser una fecha pasada")
        LocalDate fechaNacimiento,

        @NotBlank(message = "no puede estar vacío")
        @Size(max = 20, message = "máximo 20 caracteres")
        String genero,

        @NotBlank(message = "no puede estar vacío")
        @Size(max = 40, message = "máximo 40 caracteres")
        String comuna,

        @NotBlank(message = "no puede estar vacío")
        @Pattern(regexp = "^9\\d{8}$", message = "debe tener 9 dígitos y empezar con 9")
        String celular,

        @NotBlank(message = "no puede estar vacío")
        @Email(message = "correo inválido")
        @Size(max = 80, message = "máximo 80 caracteres")
        String email,

        @NotBlank(message = "no puede estar vacío")
        @Size(max = 40, message = "máximo 40 caracteres")
        String actividadActual,

        @Size(max = 60, message = "máximo 60 caracteres")
        String otraActividad,

        @NotBlank(message = "no puede estar vacío")
        @Size(max = 80, message = "máximo 80 caracteres")
        String establecimiento,

        @NotBlank(message = "no puede estar vacío")
        @Size(max = 40, message = "máximo 40 caracteres")
        String comunaEstablecimiento,

        @NotBlank(message = "no puede estar vacío")
        @Size(max = 80, message = "máximo 80 caracteres")
        String jornada,

        @NotEmpty(message = "debe elegir al menos una sede")
        List<@NotBlank(message = "no puede estar vacía") @Size(max = 60) String> sedes,

        @NotEmpty(message = "debe elegir al menos una carrera")
        @Size(max = 3, message = "máximo 3 carreras")
        List<@NotBlank(message = "no puede estar vacía") @Size(max = 120) String> carreras,

        @NotBlank(message = "no puede estar vacío")
        @Pattern(regexp = "^(Alto|Medio|Bajo)$", message = "debe ser Alto, Medio o Bajo")
        String nivelInteres,

        @NotNull(message = "es obligatoria")
        @Min(value = 1, message = "debe estar entre 1 y 4")
        @Max(value = 4, message = "debe estar entre 1 y 4")
        Integer afirmacion,

        @Positive(message = "debe ser un id positivo")
        Long eventoId,

        Instant fechaCaptura
) {
}
