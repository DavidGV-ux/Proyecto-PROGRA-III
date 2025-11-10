package com.uptc.scrsds.casos.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class CasoDtos {

  public static class CreateCasoRequest {

    @NotNull
    private Long personaId;

    @NotBlank
    private String condicionVulnerabilidad;

    @NotBlank
    private String estadoActual;

    private String detallesAdicionales;

    public Long getPersonaId() {
      return personaId;
    }

    public void setPersonaId(Long personaId) {
      this.personaId = personaId;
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
  }

  public static class UpdateCasoRequest {

    @NotNull
    private Long personaId;

    @NotBlank
    private String condicionVulnerabilidad;

    @NotBlank
    private String estadoActual;

    private String detallesAdicionales;

    public Long getPersonaId() {
      return personaId;
    }

    public void setPersonaId(Long personaId) {
      this.personaId = personaId;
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
  }

  public static class UpdateEstadoRequest {

    @NotBlank
    private String estado;

    public String getEstado() {
      return estado;
    }

    public void setEstado(String estado) {
      this.estado = estado;
    }
  }
}
