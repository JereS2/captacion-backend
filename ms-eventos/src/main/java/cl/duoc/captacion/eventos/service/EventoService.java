package cl.duoc.captacion.eventos.service;

import cl.duoc.captacion.eventos.dto.EventoRequest;
import cl.duoc.captacion.eventos.dto.EventoResponse;
import cl.duoc.captacion.eventos.entity.EstadoEvento;
import cl.duoc.captacion.eventos.entity.Evento;
import cl.duoc.captacion.eventos.exception.RecursoNoEncontradoException;
import cl.duoc.captacion.eventos.mapper.EventoMapper;
import cl.duoc.captacion.eventos.repository.EventoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class EventoService {

    private final EventoRepository repository;
    private final EventoMapper mapper;

    public EventoService(EventoRepository repository, EventoMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public List<EventoResponse> listar(EstadoEvento estado) {
        List<Evento> eventos = estado == null
                ? repository.findAllByOrderByFechaDesc()
                : repository.findByEstadoOrderByFechaDesc(estado);
        return eventos.stream().map(mapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public EventoResponse obtener(Long id) {
        return mapper.toResponse(buscar(id));
    }

    public EventoResponse crear(EventoRequest request) {
        return mapper.toResponse(repository.save(mapper.toEntity(request)));
    }

    public EventoResponse actualizar(Long id, EventoRequest request) {
        Evento evento = buscar(id);
        mapper.copiar(request, evento);
        return mapper.toResponse(repository.save(evento));
    }

    public void eliminar(Long id) {
        repository.delete(buscar(id));
    }

    private Evento buscar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el evento con id " + id));
    }
}
