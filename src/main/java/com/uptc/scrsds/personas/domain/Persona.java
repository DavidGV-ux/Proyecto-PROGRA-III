package com.uptc.scrsds.personas.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "personas")
public class Persona {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, unique = true, length = 20)
  private String cedula;

  @Column(nullable = false, length = 120)
  private String nombre;

  @Column(nullable = false)
  private Integer edad;

  @Column(length = 20)
  private String telefono;

  @Column(length = 100)
  private String email;

  @Column(length = 200)
  private String direccion;

  @Column(length = 50)
  private String contactoEmergencia;

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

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
