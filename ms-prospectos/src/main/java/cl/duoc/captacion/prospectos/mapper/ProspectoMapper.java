package cl.duoc.captacion.prospectos.mapper;

import cl.duoc.captacion.prospectos.dto.ProspectoRequest;
import cl.duoc.captacion.prospectos.dto.ProspectoResponse;
import cl.duoc.captacion.prospectos.entity.Prospecto;
import cl.duoc.captacion.prospectos.util.RutValidator;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;

@Component
public class ProspectoMapper {

    /** Copia los datos del request sobre la entidad (nueva o existente). El id no se toca aquí. */
    public void copiar(ProspectoRequest r, Prospecto p) {
        p.setRut(RutValidator.normalizar(r.rut()));
        p.setNombre(r.nombre().trim());
        p.setApellidoPaterno(r.apellidoPaterno().trim());
        p.setApellidoMaterno(vacioANull(r.apellidoMaterno()));
        p.setFechaNacimiento(r.fechaNacimiento());
        p.setGenero(r.genero().trim());
        p.setComuna(r.comuna().trim());
        p.setCelular(r.celular());
        p.setEmail(r.email().trim().toLowerCase());
        p.setActividadActual(r.actividadActual().trim());
        p.setOtraActividad(vacioANull(r.otraActividad()));
        p.setEstablecimiento(r.establecimiento().trim());
        p.setComunaEstablecimiento(r.comunaEstablecimiento().trim());
        p.setJornada(r.jornada().trim());
        p.setNivelInteres(r.nivelInteres());
        p.setAfirmacion(r.afirmacion());
        p.setEventoId(r.eventoId());
        if (r.fechaCaptura() != null) {
            p.setFechaCaptura(r.fechaCaptura());
        } else if (p.getFechaCaptura() == null) {
            p.setFechaCaptura(Instant.now());
        }
        // Se reemplaza el contenido (no la lista) para que Hibernate detecte bien los cambios
        reemplazar(p.getSedes(), sinRepetidos(r.sedes()));
        reemplazar(p.getCarreras(), sinRepetidos(r.carreras()));
    }

    public ProspectoResponse toResponse(Prospecto p) {
        return new ProspectoResponse(
                p.getId(),
                p.getRut(),
                p.getNombre(),
                p.getApellidoPaterno(),
                p.getApellidoMaterno(),
                p.getFechaNacimiento(),
                p.getGenero(),
                p.getComuna(),
                p.getCelular(),
                p.getEmail(),
                p.getActividadActual(),
                p.getOtraActividad(),
                p.getEstablecimiento(),
                p.getComunaEstablecimiento(),
                p.getJornada(),
                List.copyOf(p.getSedes()),
                List.copyOf(p.getCarreras()),
                p.getNivelInteres(),
                p.getAfirmacion(),
                p.getEventoId(),
                p.getFechaCaptura(),
                p.getCreatedAt(),
                p.getUpdatedAt()
        );
    }

    /** Mantiene el orden (importante en carreras, donde el orden es la prioridad). */
    private List<String> sinRepetidos(List<String> valores) {
        return new ArrayList<>(new LinkedHashSet<>(valores.stream().map(String::trim).toList()));
    }

    private void reemplazar(List<String> destino, List<String> valores) {
        destino.clear();
        destino.addAll(valores);
    }

    private String vacioANull(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }
}
