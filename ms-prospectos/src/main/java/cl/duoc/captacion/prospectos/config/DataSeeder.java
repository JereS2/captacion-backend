package cl.duoc.captacion.prospectos.config;

import cl.duoc.captacion.prospectos.dto.ProspectoRequest;
import cl.duoc.captacion.prospectos.entity.Prospecto;
import cl.duoc.captacion.prospectos.mapper.ProspectoMapper;
import cl.duoc.captacion.prospectos.repository.ProspectoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

/**
 * Carga 5 prospectos de ejemplo si la tabla está vacía. Los RUT son válidos según módulo 11.
 * Los eventoId 1 y 2 corresponden a los eventos que siembra ms-eventos en una base nueva.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private static final String DIURNA = "Diurna - La V: 08.30 a 19.00 hrs";
    private static final String VESPERTINA = "Vespertina - La V: 19.00 a 22.45 S: 08.30 a 16.00 hrs";

    private final ProspectoRepository repository;
    private final ProspectoMapper mapper;

    public DataSeeder(ProspectoRepository repository, ProspectoMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public void run(String... args) {
        if (repository.count() > 0) {
            return;
        }
        List<ProspectoRequest> ejemplos = List.of(
                new ProspectoRequest("6f1c2a4e-1b7d-4c1e-9a52-3d0e8b9f1a01", "20456789-1",
                        "Camila", "Rojas", "Fuentes", LocalDate.of(2008, 3, 14), "Femenino", "Santiago",
                        "912345678", "camila.rojas@gmail.com", "4° Medio", null,
                        "Instituto Nacional", "Santiago", DIURNA,
                        List.of("Alameda", "Antonio Varas"),
                        List.of("Ingeniería en Informática", "Analista Programador"),
                        "Alto", 2, 1L, Instant.parse("2026-10-15T14:20:00Z")),
                new ProspectoRequest("6f1c2a4e-1b7d-4c1e-9a52-3d0e8b9f1a02", "19876543-0",
                        "Matías", "González", "Pérez", LocalDate.of(2007, 7, 2), "Masculino", "Providencia",
                        "987654321", "matias.gonzalez@outlook.com", "Egresado Enseñanza Media", null,
                        "Liceo Lastarria", "Providencia", VESPERTINA,
                        List.of("Antonio Varas"),
                        List.of("Ingeniería en Marketing Digital", "Ingeniería en Informática", "Publicidad"),
                        "Medio", 1, 1L, Instant.parse("2026-10-15T15:05:00Z")),
                new ProspectoRequest("6f1c2a4e-1b7d-4c1e-9a52-3d0e8b9f1a03", "21345678-4",
                        "Valentina", "Muñoz", "Soto", LocalDate.of(2008, 11, 23), "Femenino", "Maipú",
                        "934567812", "vale.munoz@gmail.com", "4° Medio", null,
                        "Liceo Bicentenario de Maipú", "Maipú", DIURNA,
                        List.of("Maipú", "Plaza Oeste"),
                        List.of("Técnico de Enfermería", "Ingeniería en Informática"),
                        "Alto", 4, 2L, Instant.parse("2026-11-28T13:10:00Z")),
                new ProspectoRequest("6f1c2a4e-1b7d-4c1e-9a52-3d0e8b9f1a04", "18765432-7",
                        "Benjamín", "Silva", null, LocalDate.of(2005, 1, 30), "Masculino", "Cerrillos",
                        "956781234", "benja.silva@yahoo.com", "Otra", "Trabajando en retail",
                        "Liceo Bicentenario de Maipú", "Maipú", VESPERTINA,
                        List.of("Plaza Oeste"),
                        List.of("Analista Programador"),
                        "Bajo", 3, 2L, Instant.parse("2026-11-28T13:45:00Z")),
                new ProspectoRequest("6f1c2a4e-1b7d-4c1e-9a52-3d0e8b9f1a05", "22109876-5",
                        "Isidora", "Contreras", "Lagos", LocalDate.of(2008, 5, 9), "No indica", "Viña del Mar",
                        "978123456", "isidora.contreras@gmail.com", "4° Medio", null,
                        "Colegio Los Pinos", "Viña del Mar", DIURNA,
                        List.of("Viña del Mar", "Valparaíso"),
                        List.of("Gastronomía Internacional", "Técnico en Turismo y Hospitalidad"),
                        "Medio", 2, null, Instant.parse("2026-11-20T18:30:00Z"))
        );

        List<Prospecto> prospectos = ejemplos.stream().map(request -> {
            Prospecto p = new Prospecto();
            p.setId(request.id());
            mapper.copiar(request, p);
            return p;
        }).toList();
        repository.saveAll(prospectos);
        log.info("Se cargaron {} prospectos de ejemplo", prospectos.size());
    }
}
