package cl.duoc.captacion.eventos.config;

import cl.duoc.captacion.eventos.entity.EstadoEvento;
import cl.duoc.captacion.eventos.entity.Evento;
import cl.duoc.captacion.eventos.entity.TipoEvento;
import cl.duoc.captacion.eventos.repository.EventoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

/** Carga eventos de ejemplo solo si la tabla está vacía, para no duplicarlos en cada arranque. */
@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final EventoRepository repository;

    public DataSeeder(EventoRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        if (repository.count() > 0) {
            return;
        }
        repository.saveAll(List.of(
                evento("Feria Vocacional Santiago 2026", "Estación Mapocho", "Santiago",
                        LocalDate.of(2026, 10, 15), TipoEvento.FERIA, EstadoEvento.FINALIZADO),
                evento("Charla de carreras 4° medio", "Liceo Bicentenario de Maipú", "Maipú",
                        LocalDate.of(2026, 11, 28), TipoEvento.COLEGIO, EstadoEvento.EN_CURSO),
                evento("Expo Educación Viña del Mar", "Centro de Eventos Sporting", "Viña del Mar",
                        LocalDate.of(2026, 12, 10), TipoEvento.FERIA, EstadoEvento.PLANIFICADO)
        ));
        log.info("Se cargaron {} eventos de ejemplo", repository.count());
    }

    private Evento evento(String nombre, String establecimiento, String comuna,
                          LocalDate fecha, TipoEvento tipo, EstadoEvento estado) {
        Evento e = new Evento();
        e.setNombre(nombre);
        e.setEstablecimiento(establecimiento);
        e.setComuna(comuna);
        e.setFecha(fecha);
        e.setTipo(tipo);
        e.setEstado(estado);
        return e;
    }
}
