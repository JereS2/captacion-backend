package cl.duoc.captacion.prospectos.dto;

/**
 * Una fila del reporte de carreras.
 *
 * @param total         prospectos que eligieron la carrera en cualquier prioridad
 * @param primeraOpcion prospectos que la eligieron como primera prioridad
 */
public record CarreraReporte(String carrera, long total, long primeraOpcion) {
}
