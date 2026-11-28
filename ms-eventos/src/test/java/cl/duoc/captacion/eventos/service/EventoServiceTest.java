package cl.duoc.captacion.eventos.service;

import cl.duoc.captacion.eventos.dto.EventoRequest;
import cl.duoc.captacion.eventos.dto.EventoResponse;
import cl.duoc.captacion.eventos.entity.EstadoEvento;
import cl.duoc.captacion.eventos.entity.Evento;
import cl.duoc.captacion.eventos.entity.TipoEvento;
import cl.duoc.captacion.eventos.exception.RecursoNoEncontradoException;
import cl.duoc.captacion.eventos.mapper.EventoMapper;
import cl.duoc.captacion.eventos.repository.EventoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EventoServiceTest {

    @Mock
    private EventoRepository repository;

    private EventoService service;

    @BeforeEach
    void setUp() {
        service = new EventoService(repository, new EventoMapper());
    }

    @Test
    void crear_sinEstado_quedaPlanificado() {
        when(repository.save(any(Evento.class))).thenAnswer(inv -> {
            Evento e = inv.getArgument(0);
            e.setId(10L);
            return e;
        });

        EventoResponse respuesta = service.crear(request("  Feria Puente Alto ", null));

        ArgumentCaptor<Evento> guardado = ArgumentCaptor.forClass(Evento.class);
        verify(repository).save(guardado.capture());
        assertThat(guardado.getValue().getEstado()).isEqualTo(EstadoEvento.PLANIFICADO);
        assertThat(guardado.getValue().getNombre()).isEqualTo("Feria Puente Alto");
        assertThat(respuesta.id()).isEqualTo(10L);
    }

    @Test
    void listar_conEstado_usaElFiltro() {
        Evento enCurso = existente(1L);
        enCurso.setEstado(EstadoEvento.EN_CURSO);
        when(repository.findByEstadoOrderByFechaDesc(EstadoEvento.EN_CURSO)).thenReturn(List.of(enCurso));

        List<EventoResponse> lista = service.listar(EstadoEvento.EN_CURSO);

        assertThat(lista).singleElement().extracting(EventoResponse::estado).isEqualTo(EstadoEvento.EN_CURSO);
        verify(repository, never()).findAllByOrderByFechaDesc();
    }

    @Test
    void obtener_inexistente_lanza404() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.obtener(99L))
                .isInstanceOf(RecursoNoEncontradoException.class)
                .hasMessageContaining("99");
    }

    @Test
    void actualizar_existente_reemplazaLosDatos() {
        Evento evento = existente(5L);
        when(repository.findById(5L)).thenReturn(Optional.of(evento));
        when(repository.save(evento)).thenReturn(evento);

        EventoResponse respuesta = service.actualizar(5L, request("Feria renovada", EstadoEvento.FINALIZADO));

        assertThat(respuesta.nombre()).isEqualTo("Feria renovada");
        assertThat(respuesta.estado()).isEqualTo(EstadoEvento.FINALIZADO);
    }

    @Test
    void eliminar_inexistente_noBorraNada() {
        when(repository.findById(7L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.eliminar(7L)).isInstanceOf(RecursoNoEncontradoException.class);
        verify(repository, never()).delete(any());
    }

    private EventoRequest request(String nombre, EstadoEvento estado) {
        return new EventoRequest(nombre, "Liceo A-123", "Puente Alto",
                LocalDate.of(2026, 12, 1), TipoEvento.FERIA, estado);
    }

    private Evento existente(Long id) {
        Evento e = new Evento();
        e.setId(id);
        e.setNombre("Feria original");
        e.setEstablecimiento("Liceo A-123");
        e.setComuna("Puente Alto");
        e.setFecha(LocalDate.of(2026, 11, 1));
        e.setTipo(TipoEvento.FERIA);
        e.setEstado(EstadoEvento.PLANIFICADO);
        return e;
    }
}
