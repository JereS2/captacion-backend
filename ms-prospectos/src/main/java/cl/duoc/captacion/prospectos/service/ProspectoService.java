package cl.duoc.captacion.prospectos.service;

import cl.duoc.captacion.prospectos.dto.BatchResultado;
import cl.duoc.captacion.prospectos.dto.CarreraReporte;
import cl.duoc.captacion.prospectos.dto.ProspectoRequest;
import cl.duoc.captacion.prospectos.dto.ProspectoResponse;
import cl.duoc.captacion.prospectos.entity.Prospecto;
import cl.duoc.captacion.prospectos.exception.RecursoDuplicadoException;
import cl.duoc.captacion.prospectos.exception.RecursoNoEncontradoException;
import cl.duoc.captacion.prospectos.exception.ValidacionException;
import cl.duoc.captacion.prospectos.mapper.ProspectoMapper;
import cl.duoc.captacion.prospectos.repository.ProspectoRepository;
import cl.duoc.captacion.prospectos.util.RutValidator;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionOperations;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class ProspectoService {

    static final String OTRA_ACTIVIDAD = "Otra";

    private final ProspectoRepository repository;
    private final ProspectoMapper mapper;
    private final Validator validator;
    private final TransactionOperations transacciones;

    public ProspectoService(ProspectoRepository repository, ProspectoMapper mapper,
                            Validator validator, TransactionOperations transacciones) {
        this.repository = repository;
        this.mapper = mapper;
        this.validator = validator;
        this.transacciones = transacciones;
    }

    @Transactional(readOnly = true)
    public List<ProspectoResponse> listar(Long eventoId) {
        List<Prospecto> prospectos = eventoId == null
                ? repository.findAllByOrderByFechaCapturaDesc()
                : repository.findByEventoIdOrderByFechaCapturaDesc(eventoId);
        return prospectos.stream().map(mapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public ProspectoResponse obtener(String id) {
        return mapper.toResponse(buscar(id));
    }

    public ProspectoResponse crear(ProspectoRequest request) {
        validarReglas(request);
        String id = request.id() != null ? request.id().toLowerCase() : UUID.randomUUID().toString();
        if (repository.existsById(id)) {
            throw new RecursoDuplicadoException("Ya existe un prospecto con id " + id);
        }
        verificarRutDisponible(request.rut(), id);

        Prospecto prospecto = new Prospecto();
        prospecto.setId(id);
        mapper.copiar(request, prospecto);
        return mapper.toResponse(repository.saveAndFlush(prospecto));
    }

    /** El id de la ruta manda: si el cuerpo trae otro id, se ignora. */
    public ProspectoResponse actualizar(String id, ProspectoRequest request) {
        Prospecto prospecto = buscar(id);
        validarReglas(request);
        verificarRutDisponible(request.rut(), prospecto.getId());

        mapper.copiar(request, prospecto);
        return mapper.toResponse(repository.saveAndFlush(prospecto));
    }

    public void eliminar(String id) {
        repository.delete(buscar(id));
    }

    /**
     * Sincronización masiva desde la app. Es idempotente por id: si el prospecto ya existe se
     * actualiza, si no se crea. Cada elemento va en su propia transacción, así un cupón con
     * errores se informa en "rechazados" sin impedir que se guarden los demás.
     */
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public BatchResultado sincronizar(List<ProspectoRequest> lote) {
        int creados = 0;
        int actualizados = 0;
        List<BatchResultado.Rechazo> rechazados = new ArrayList<>();

        for (int i = 0; i < lote.size(); i++) {
            ProspectoRequest request = lote.get(i);
            Optional<String> error = erroresDeFormato(request);
            if (error.isPresent()) {
                rechazados.add(rechazo(i, request, error.get()));
                continue;
            }
            try {
                boolean creado = Boolean.TRUE.equals(transacciones.execute(estado -> upsert(request)));
                if (creado) {
                    creados++;
                } else {
                    actualizados++;
                }
            } catch (ValidacionException ex) {
                rechazados.add(rechazo(i, request, ex.getCampo() + ": " + ex.getMessage()));
            } catch (RecursoDuplicadoException ex) {
                rechazados.add(rechazo(i, request, ex.getMessage()));
            } catch (DataIntegrityViolationException ex) {
                rechazados.add(rechazo(i, request, "Conflicto con datos existentes"));
            }
        }
        return new BatchResultado(lote.size(), creados, actualizados, rechazados);
    }

    @Transactional(readOnly = true)
    public List<CarreraReporte> reporteCarreras(Long eventoId) {
        return repository.contarCarreras(eventoId);
    }

    // ---------- Funciones de ayuda ----------

    /** Devuelve true si el prospecto se creó, false si se actualizó. */
    private boolean upsert(ProspectoRequest request) {
        validarReglas(request);
        String id = request.id().toLowerCase();
        Optional<Prospecto> existente = repository.findById(id);
        verificarRutDisponible(request.rut(), id);

        Prospecto prospecto = existente.orElseGet(() -> {
            Prospecto nuevo = new Prospecto();
            nuevo.setId(id);
            return nuevo;
        });
        mapper.copiar(request, prospecto);
        repository.saveAndFlush(prospecto);
        return existente.isEmpty();
    }

    /** Reglas que Bean Validation no cubre por sí sola. */
    private void validarReglas(ProspectoRequest request) {
        if (!RutValidator.esValido(request.rut())) {
            throw new ValidacionException("rut", "dígito verificador incorrecto");
        }
        if (OTRA_ACTIVIDAD.equalsIgnoreCase(request.actividadActual().trim())
                && (request.otraActividad() == null || request.otraActividad().isBlank())) {
            throw new ValidacionException("otraActividad", "debe especificar la actividad cuando es \"Otra\"");
        }
    }

    /** Un RUT solo puede pertenecer a un prospecto; el mismo prospecto sí puede conservarlo al actualizar. */
    private void verificarRutDisponible(String rut, String idPropio) {
        String normalizado = RutValidator.normalizar(rut);
        repository.findByRut(normalizado)
                .filter(otro -> !otro.getId().equals(idPropio))
                .ifPresent(otro -> {
                    throw new RecursoDuplicadoException("Ya existe un prospecto con RUT " + normalizado);
                });
    }

    /** En /batch los elementos se validan uno a uno, para poder informar cuál falló. */
    private Optional<String> erroresDeFormato(ProspectoRequest request) {
        if (request == null) {
            return Optional.of("elemento vacío");
        }
        if (request.id() == null) {
            return Optional.of("id: es obligatorio al sincronizar");
        }
        String errores = validator.validate(request).stream()
                .sorted(Comparator.comparing(v -> v.getPropertyPath().toString()))
                .map(this::describir)
                .collect(Collectors.joining("; "));
        return errores.isEmpty() ? Optional.empty() : Optional.of(errores);
    }

    private String describir(ConstraintViolation<ProspectoRequest> violacion) {
        return violacion.getPropertyPath() + ": " + violacion.getMessage();
    }

    private BatchResultado.Rechazo rechazo(int indice, ProspectoRequest request, String motivo) {
        return request == null
                ? new BatchResultado.Rechazo(indice, null, null, motivo)
                : new BatchResultado.Rechazo(indice, request.id(), request.rut(), motivo);
    }

    private Prospecto buscar(String id) {
        return repository.findById(id.toLowerCase())
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el prospecto con id " + id));
    }
}
