package cl.duoc.captacion.prospectos.repository;

import cl.duoc.captacion.prospectos.dto.CarreraReporte;
import cl.duoc.captacion.prospectos.entity.Prospecto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProspectoRepository extends JpaRepository<Prospecto, String> {

    List<Prospecto> findAllByOrderByFechaCapturaDesc();

    List<Prospecto> findByEventoIdOrderByFechaCapturaDesc(Long eventoId);

    Optional<Prospecto> findByRut(String rut);

    /**
     * Cuántos prospectos eligieron cada carrera (total) y cuántos la marcaron como primera opción.
     * index(c) es la prioridad guardada en la columna de orden de la lista.
     */
    @Query("""
            select new cl.duoc.captacion.prospectos.dto.CarreraReporte(
                c, count(p), sum(case when index(c) = 0 then 1L else 0L end))
            from Prospecto p join p.carreras c
            where :eventoId is null or p.eventoId = :eventoId
            group by c
            order by count(p) desc, c asc
            """)
    List<CarreraReporte> contarCarreras(@Param("eventoId") Long eventoId);
}
