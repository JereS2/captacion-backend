package cl.duoc.captacion.eventos.mapper;

import cl.duoc.captacion.eventos.dto.EventoRequest;
import cl.duoc.captacion.eventos.dto.EventoResponse;
import cl.duoc.captacion.eventos.entity.EstadoEvento;
import cl.duoc.captacion.eventos.entity.Evento;
import org.springframework.stereotype.Component;

@Component
public class EventoMapper {

    public Evento toEntity(EventoRequest request) {
        Evento evento = new Evento();
        copiar(request, evento);
        return evento;
    }

    /** Copia los datos del request sobre una entidad existente (usado al actualizar). */
    public void copiar(EventoRequest request, Evento evento) {
        evento.setNombre(request.nombre().trim());
        evento.setEstablecimiento(request.establecimiento().trim());
        evento.setComuna(request.comuna().trim());
        evento.setFecha(request.fecha());
        evento.setTipo(request.tipo());
        evento.setEstado(request.estado() != null ? request.estado() : EstadoEvento.PLANIFICADO);
    }

    public EventoResponse toResponse(Evento evento) {
        return new EventoResponse(
                evento.getId(),
                evento.getNombre(),
                evento.getEstablecimiento(),
                evento.getComuna(),
                evento.getFecha(),
                evento.getTipo(),
                evento.getEstado(),
                evento.getCreatedAt()
        );
    }
}
