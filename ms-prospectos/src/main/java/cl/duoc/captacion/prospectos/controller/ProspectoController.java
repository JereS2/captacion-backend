package cl.duoc.captacion.prospectos.controller;

import cl.duoc.captacion.prospectos.dto.BatchResultado;
import cl.duoc.captacion.prospectos.dto.CarreraReporte;
import cl.duoc.captacion.prospectos.dto.ProspectoRequest;
import cl.duoc.captacion.prospectos.dto.ProspectoResponse;
import cl.duoc.captacion.prospectos.service.ProspectoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/prospectos")
@Tag(name = "Prospectos", description = "Cupones de captación llenados en la app")
public class ProspectoController {

    private final ProspectoService service;

    public ProspectoController(ProspectoService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Lista los prospectos, del más reciente al más antiguo; filtro opcional por evento")
    public List<ProspectoResponse> listar(@RequestParam(required = false) Long eventoId) {
        return service.listar(eventoId);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtiene un prospecto por id")
    public ProspectoResponse obtener(@PathVariable String id) {
        return service.obtener(id);
    }

    @PostMapping
    @Operation(summary = "Crea un prospecto (409 si el RUT o el id ya existen)")
    public ResponseEntity<ProspectoResponse> crear(@Valid @RequestBody ProspectoRequest request) {
        ProspectoResponse creado = service.crear(request);
        URI ubicacion = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(creado.id()).toUri();
        return ResponseEntity.created(ubicacion).body(creado);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Reemplaza los datos de un prospecto")
    public ProspectoResponse actualizar(@PathVariable String id, @Valid @RequestBody ProspectoRequest request) {
        return service.actualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Elimina un prospecto")
    public ResponseEntity<Void> eliminar(@PathVariable String id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/batch")
    @Operation(summary = "Sincroniza un lote de cupones desde la app (idempotente por id)")
    public BatchResultado sincronizar(
            @RequestBody
            @NotEmpty(message = "El lote no puede estar vacío")
            @Size(max = 500, message = "El lote admite como máximo 500 prospectos")
            List<ProspectoRequest> lote) {
        return service.sincronizar(lote);
    }

    @GetMapping("/reportes/carreras")
    @Operation(summary = "Carreras más elegidas: total y cuántas veces fueron primera opción")
    public List<CarreraReporte> reporteCarreras(@RequestParam(required = false) Long eventoId) {
        return service.reporteCarreras(eventoId);
    }
}
