package cl.duoc.captacion.prospectos.entity;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Prospecto captado con el cupón digital. Refleja la entidad Room de la app Android.
 * El id es un UUID generado en el teléfono, lo que permite sincronizar sin duplicar.
 */
@Entity
@Table(name = "prospectos", indexes = @Index(name = "idx_prospectos_evento", columnList = "eventoId"))
public class Prospecto {

    @Id
    @Column(length = 36)
    private String id;

    @Column(nullable = false, unique = true, length = 10)
    private String rut;

    @Column(nullable = false, length = 50)
    private String nombre;

    @Column(nullable = false, length = 50)
    private String apellidoPaterno;

    @Column(length = 50)
    private String apellidoMaterno;

    @Column(nullable = false)
    private LocalDate fechaNacimiento;

    @Column(nullable = false, length = 20)
    private String genero;

    @Column(nullable = false, length = 40)
    private String comuna;

    @Column(nullable = false, length = 9)
    private String celular;

    @Column(nullable = false, length = 80)
    private String email;

    @Column(nullable = false, length = 40)
    private String actividadActual;

    @Column(length = 60)
    private String otraActividad;

    @Column(nullable = false, length = 80)
    private String establecimiento;

    @Column(nullable = false, length = 40)
    private String comunaEstablecimiento;

    @Column(nullable = false, length = 80)
    private String jornada;

    @ElementCollection
    @CollectionTable(name = "prospecto_sedes", joinColumns = @JoinColumn(name = "prospecto_id"))
    @OrderColumn(name = "posicion")
    @Column(name = "sede", nullable = false, length = 60)
    private List<String> sedes = new ArrayList<>();

    // La posición en la lista es la prioridad: 0 = primera opción
    @ElementCollection
    @CollectionTable(name = "prospecto_carreras", joinColumns = @JoinColumn(name = "prospecto_id"))
    @OrderColumn(name = "prioridad")
    @Column(name = "carrera", nullable = false, length = 120)
    private List<String> carreras = new ArrayList<>();

    @Column(nullable = false, length = 10)
    private String nivelInteres;

    @Column(nullable = false)
    private int afirmacion;

    private Long eventoId;

    @Column(nullable = false)
    private Instant fechaCaptura;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private Instant updatedAt;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getRut() { return rut; }
    public void setRut(String rut) { this.rut = rut; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getApellidoPaterno() { return apellidoPaterno; }
    public void setApellidoPaterno(String apellidoPaterno) { this.apellidoPaterno = apellidoPaterno; }

    public String getApellidoMaterno() { return apellidoMaterno; }
    public void setApellidoMaterno(String apellidoMaterno) { this.apellidoMaterno = apellidoMaterno; }

    public LocalDate getFechaNacimiento() { return fechaNacimiento; }
    public void setFechaNacimiento(LocalDate fechaNacimiento) { this.fechaNacimiento = fechaNacimiento; }

    public String getGenero() { return genero; }
    public void setGenero(String genero) { this.genero = genero; }

    public String getComuna() { return comuna; }
    public void setComuna(String comuna) { this.comuna = comuna; }

    public String getCelular() { return celular; }
    public void setCelular(String celular) { this.celular = celular; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getActividadActual() { return actividadActual; }
    public void setActividadActual(String actividadActual) { this.actividadActual = actividadActual; }

    public String getOtraActividad() { return otraActividad; }
    public void setOtraActividad(String otraActividad) { this.otraActividad = otraActividad; }

    public String getEstablecimiento() { return establecimiento; }
    public void setEstablecimiento(String establecimiento) { this.establecimiento = establecimiento; }

    public String getComunaEstablecimiento() { return comunaEstablecimiento; }
    public void setComunaEstablecimiento(String comunaEstablecimiento) { this.comunaEstablecimiento = comunaEstablecimiento; }

    public String getJornada() { return jornada; }
    public void setJornada(String jornada) { this.jornada = jornada; }

    public List<String> getSedes() { return sedes; }
    public void setSedes(List<String> sedes) { this.sedes = sedes; }

    public List<String> getCarreras() { return carreras; }
    public void setCarreras(List<String> carreras) { this.carreras = carreras; }

    public String getNivelInteres() { return nivelInteres; }
    public void setNivelInteres(String nivelInteres) { this.nivelInteres = nivelInteres; }

    public int getAfirmacion() { return afirmacion; }
    public void setAfirmacion(int afirmacion) { this.afirmacion = afirmacion; }

    public Long getEventoId() { return eventoId; }
    public void setEventoId(Long eventoId) { this.eventoId = eventoId; }

    public Instant getFechaCaptura() { return fechaCaptura; }
    public void setFechaCaptura(Instant fechaCaptura) { this.fechaCaptura = fechaCaptura; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
