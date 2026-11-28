package cl.duoc.captacion.eventos.repository;

import cl.duoc.captacion.eventos.entity.EstadoEvento;
import cl.duoc.captacion.eventos.entity.Evento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EventoRepository extends JpaRepository<Evento, Long> {

    List<Evento> findAllByOrderByFechaDesc();

    List<Evento> findByEstadoOrderByFechaDesc(EstadoEvento estado);
}
