package cl.duoc.captacion.prospectos.service;

import cl.duoc.captacion.prospectos.dto.BatchResultado;
import cl.duoc.captacion.prospectos.dto.ProspectoRequest;
import cl.duoc.captacion.prospectos.dto.ProspectoResponse;
import cl.duoc.captacion.prospectos.entity.Prospecto;
import cl.duoc.captacion.prospectos.exception.RecursoDuplicadoException;
import cl.duoc.captacion.prospectos.exception.RecursoNoEncontradoException;
import cl.duoc.captacion.prospectos.exception.ValidacionException;
import cl.duoc.captacion.prospectos.mapper.ProspectoMapper;
import cl.duoc.captacion.prospectos.repository.ProspectoRepository;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.transaction.support.TransactionOperations;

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
class ProspectoServiceTest {

    private static final String ID = "6f1c2a4e-1b7d-4c1e-9a52-3d0e8b9f1a01";
    private static final String OTRO_ID = "6f1c2a4e-1b7d-4c1e-9a52-3d0e8b9f1a99";
    private static final String RUT = "20456789-1";

    private static ValidatorFactory validatorFactory;

    @Mock
    private ProspectoRepository repository;

    private ProspectoService service;

    @BeforeAll
    static void crearValidador() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
    }

    @AfterAll
    static void cerrarValidador() {
        validatorFactory.close();
    }

    @BeforeEach
    void setUp() {
        Validator validator = validatorFactory.getValidator();
        // Sin base de datos real, las transacciones del lote se ejecutan directamente
        service = new ProspectoService(repository, new ProspectoMapper(), validator,
                TransactionOperations.withoutTransaction());
    }

    @Test
    void crear_valido_generaIdYNormalizaDatos() {
        when(repository.saveAndFlush(any(Prospecto.class))).thenAnswer(inv -> inv.getArgument(0));

        ProspectoResponse respuesta = service.crear(request(null, "20456789-1", List.of("A", "B", "A")));

        ArgumentCaptor<Prospecto> guardado = ArgumentCaptor.forClass(Prospecto.class);
        verify(repository).saveAndFlush(guardado.capture());
        assertThat(guardado.getValue().getId()).hasSize(36);
        assertThat(guardado.getValue().getEmail()).isEqualTo("camila@gmail.com");
        // Las carreras repetidas se descartan sin perder el orden de prioridad
        assertThat(respuesta.carreras()).containsExactly("A", "B");
        assertThat(respuesta.fechaCaptura()).isNotNull();
    }

    @Test
    void crear_rutConDigitoIncorrecto_lanzaValidacion() {
        assertThatThrownBy(() -> service.crear(request(null, "20456789-2", List.of("A"))))
                .isInstanceOf(ValidacionException.class)
                .extracting("campo").isEqualTo("rut");
        verify(repository, never()).saveAndFlush(any());
    }

    @Test
    void crear_rutDuplicado_lanzaConflicto() {
        when(repository.findByRut(RUT)).thenReturn(Optional.of(existente(OTRO_ID)));

        assertThatThrownBy(() -> service.crear(request(ID, RUT, List.of("A"))))
                .isInstanceOf(RecursoDuplicadoException.class)
                .hasMessageContaining(RUT);
    }

    @Test
    void crear_actividadOtraSinDetalle_lanzaValidacion() {
        ProspectoRequest r = new ProspectoRequest(null, RUT, "Camila", "Rojas", null,
                LocalDate.of(2008, 3, 14), "Femenino", "Santiago", "912345678", "camila@gmail.com",
                "Otra", " ", "Instituto Nacional", "Santiago", "Diurna", List.of("Alameda"),
                List.of("A"), "Alto", 2, null, null);

        assertThatThrownBy(() -> service.crear(r))
                .isInstanceOf(ValidacionException.class)
                .extracting("campo").isEqualTo("otraActividad");
    }

    @Test
    void actualizar_mismoRutDelPropioProspecto_estaPermitido() {
        Prospecto propio = existente(ID);
        when(repository.findById(ID)).thenReturn(Optional.of(propio));
        when(repository.findByRut(RUT)).thenReturn(Optional.of(propio));
        when(repository.saveAndFlush(propio)).thenReturn(propio);

        ProspectoResponse respuesta = service.actualizar(ID, request(null, RUT, List.of("Nueva carrera")));

        assertThat(respuesta.carreras()).containsExactly("Nueva carrera");
    }

    @Test
    void obtener_inexistente_lanza404() {
        when(repository.findById(ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.obtener(ID)).isInstanceOf(RecursoNoEncontradoException.class);
    }

    @Test
    void sincronizar_creaLosNuevosYActualizaLosExistentes() {
        String idNuevo = "6f1c2a4e-1b7d-4c1e-9a52-3d0e8b9f1a02";
        when(repository.findById(ID)).thenReturn(Optional.of(existente(ID)));
        when(repository.findById(idNuevo)).thenReturn(Optional.empty());

        BatchResultado resultado = service.sincronizar(List.of(
                request(ID, RUT, List.of("A")),
                request(idNuevo, "19876543-0", List.of("B"))));

        assertThat(resultado.recibidos()).isEqualTo(2);
        assertThat(resultado.actualizados()).isEqualTo(1);
        assertThat(resultado.creados()).isEqualTo(1);
        assertThat(resultado.rechazados()).isEmpty();
    }

    @Test
    void sincronizar_informaLosRechazadosSinDetenerElLote() {
        String idValido = "6f1c2a4e-1b7d-4c1e-9a52-3d0e8b9f1a03";
        when(repository.findById(idValido)).thenReturn(Optional.empty());

        BatchResultado resultado = service.sincronizar(List.of(
                request(null, RUT, List.of("A")),                       // sin id
                request(ID, "20456789-2", List.of("A")),                // dígito verificador malo
                request(OTRO_ID, RUT, List.of("A", "B", "C", "D")),     // más de 3 carreras
                request(idValido, "21345678-4", List.of("A"))));        // correcto

        assertThat(resultado.creados()).isEqualTo(1);
        assertThat(resultado.rechazados())
                .extracting(BatchResultado.Rechazo::indice)
                .containsExactly(0, 1, 2);
        assertThat(resultado.rechazados().get(2).motivo()).contains("carreras");
    }

    private ProspectoRequest request(String id, String rut, List<String> carreras) {
        return new ProspectoRequest(id, rut, "Camila", "Rojas", "Fuentes",
                LocalDate.of(2008, 3, 14), "Femenino", "Santiago", "912345678", "Camila@Gmail.com",
                "4° Medio", null, "Instituto Nacional", "Santiago", "Diurna",
                List.of("Alameda"), carreras, "Alto", 2, 1L, null);
    }

    private Prospecto existente(String id) {
        Prospecto p = new Prospecto();
        p.setId(id);
        new ProspectoMapper().copiar(request(id, RUT, List.of("Original")), p);
        return p;
    }
}
