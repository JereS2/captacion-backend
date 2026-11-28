package cl.duoc.captacion.eventos.dto;

import cl.duoc.captacion.eventos.entity.EstadoEvento;
import cl.duoc.captacion.eventos.entity.TipoEvento;

import java.time.Instant;
import java.time.LocalDate;

public record EventoResponse(
        Long id,
        String nombre,
        String establecimiento,
        String comuna,
        LocalDate fecha,
        TipoEvento tipo,
        EstadoEvento estado,
        Instant createdAt
) {
}
