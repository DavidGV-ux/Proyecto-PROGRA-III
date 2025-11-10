package com.uptc.scrsds.casos.domain;

import com.uptc.scrsds.personas.domain.Persona;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "casos")
public class Caso {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(optional = false, fetch = FetchType.EAGER)
  @JoinColumn(name = "persona_id", nullable = false)
  private Persona persona;

  @Column(nullable = false, length = 500)
  private String condicionVulnerabilidad;

  @Column(nullable = false, length = 50)
  private String estadoActual;

  @Column(length = 1000)
  private String detallesAdicionales;

  @Column(nullable = false)
  private LocalDateTime fechaCreacion = LocalDateTime.now();

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public Persona getPersona() {
    return persona;
  }

  public void setPersona(Persona persona) {
    this.persona = persona;
  }

  // Getters de conveniencia para acceso a datos de persona
  public String getNombrePersona() {
    return persona != null ? persona.getNombre() : null;
  }

  public Integer getEdad() {
    return persona != null ? persona.getEdad() : null;
  }

  public String getDireccion() {
    return persona != null ? persona.getDireccion() : null;
  }

  public Long getPersonaId() {
    return persona != null ? persona.getId() : null;
  }

  public String getCondicionVulnerabilidad() {
    return condicionVulnerabilidad;
  }

  public void setCondicionVulnerabilidad(String condicionVulnerabilidad) {
    this.condicionVulnerabilidad = condicionVulnerabilidad;
  }

  public String getEstadoActual() {
    return estadoActual;
  }

  public void setEstadoActual(String estadoActual) {
    this.estadoActual = estadoActual;
  }

  public String getDetallesAdicionales() {
    return detallesAdicionales;
  }

  public void setDetallesAdicionales(String detallesAdicionales) {
    this.detallesAdicionales = detallesAdicionales;
  }

  public LocalDateTime getFechaCreacion() {
    return fechaCreacion;
  }

  public void setFechaCreacion(LocalDateTime fechaCreacion) {
    this.fechaCreacion = fechaCreacion;
  }

  // Mantener compatibilidad con código existente
  public String getEstado() {
    return estadoActual;
  }

  public void setEstado(String estado) {
    this.estadoActual = estado;
  }
}
