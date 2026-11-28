package cl.duoc.captacion.prospectos.dto;

import java.util.List;

/**
 * Resumen de una sincronización masiva. La app marca como SINCRONIZADO todo lo que
 * no aparezca en {@code rechazados}; reenviar el mismo lote no crea duplicados.
 */
public record BatchResultado(
        int recibidos,
        int creados,
        int actualizados,
        List<Rechazo> rechazados
) {

    /** @param indice posición del elemento en el lote enviado (desde 0) */
    public record Rechazo(int indice, String id, String rut, String motivo) {
    }
}
