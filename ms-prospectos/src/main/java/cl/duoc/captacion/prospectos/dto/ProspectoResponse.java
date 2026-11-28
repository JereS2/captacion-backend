package cl.duoc.captacion.prospectos.dto;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public record ProspectoResponse(
        String id,
        String rut,
        String nombre,
        String apellidoPaterno,
        String apellidoMaterno,
        LocalDate fechaNacimiento,
        String genero,
        String comuna,
        String celular,
        String email,
        String actividadActual,
        String otraActividad,
        String establecimiento,
        String comunaEstablecimiento,
        String jornada,
        List<String> sedes,
        List<String> carreras,
        String nivelInteres,
        int afirmacion,
        Long eventoId,
        Instant fechaCaptura,
        Instant createdAt,
        Instant updatedAt
) {
}
