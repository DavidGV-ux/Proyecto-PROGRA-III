package com.uptc.scrsds.personas.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class PersonaDtos {

  public static class CreateOrUpdatePersonaRequest {

    @NotBlank
    private String cedula;

    @NotBlank
    private String nombre;

    @NotNull
    @Min(0)
    @Max(150)
    private Integer edad;

    private String telefono;

    @Email
    private String email;

    private String direccion;
    private String contactoEmergencia;

    public String getCedula() {
      return cedula;
    }

    public void setCedula(String cedula) {
      this.cedula = cedula;
    }

    public String getNombre() {
      return nombre;
    }

    public void setNombre(String nombre) {
      this.nombre = nombre;
    }

    public Integer getEdad() {
      return edad;
    }

    public void setEdad(Integer edad) {
      this.edad = edad;
    }

    public String getTelefono() {
      return telefono;
    }

    public void setTelefono(String telefono) {
      this.telefono = telefono;
    }

    public String getEmail() {
      return email;
    }

    public void setEmail(String email) {
      this.email = email;
    }

    public String getDireccion() {
      return direccion;
    }

    public void setDireccion(String direccion) {
      this.direccion = direccion;
    }

    public String getContactoEmergencia() {
      return contactoEmergencia;
    }

    public void setContactoEmergencia(String contactoEmergencia) {
      this.contactoEmergencia = contactoEmergencia;
    }
  }
}
