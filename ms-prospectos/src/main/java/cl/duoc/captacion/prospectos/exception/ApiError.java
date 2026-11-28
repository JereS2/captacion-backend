package cl.duoc.captacion.prospectos.exception;

import java.time.Instant;
import java.util.Map;

/**
 * Formato único de error para todas las respuestas fallidas de la API.
 * {@code fields} solo trae datos en errores de validación (campo -> mensaje).
 */
public record ApiError(
        Instant timestamp,
        int status,
        String error,
        String message,
        Map<String, String> fields
) {
}
