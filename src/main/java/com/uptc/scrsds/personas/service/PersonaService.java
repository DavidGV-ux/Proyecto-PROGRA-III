package com.uptc.scrsds.personas.service;

import com.uptc.scrsds.personas.domain.Persona;
import com.uptc.scrsds.personas.dto.PersonaDtos;
import com.uptc.scrsds.personas.repository.PersonaRepository;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PersonaService {

  private static final Logger logger = LoggerFactory.getLogger(PersonaService.class);
  private final PersonaRepository personaRepository;

  public PersonaService(PersonaRepository personaRepository) {
    this.personaRepository = personaRepository;
  }

  @Cacheable("personas")
  public List<Persona> listar() {
    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    String username = auth != null ? auth.getName() : "anon";
    logger.info("El usuario {} accedió al servicio /personas/listar", username);
    return personaRepository.findAll();
  }

  @Transactional
  @CacheEvict(value = "personas", allEntries = true)
  public Persona crear(PersonaDtos.CreateOrUpdatePersonaRequest req) {
    if (personaRepository.existsByCedula(req.getCedula())) {
      throw new IllegalArgumentException("Ya existe una persona con esa cédula");
    }
    Persona p = new Persona();
    p.setCedula(req.getCedula());
    p.setNombre(req.getNombre());
    p.setEdad(req.getEdad());
    p.setTelefono(req.getTelefono());
    p.setEmail(req.getEmail());
    p.setDireccion(req.getDireccion());
    p.setContactoEmergencia(req.getContactoEmergencia());
    return personaRepository.save(p);
  }

  @Transactional
  @CacheEvict(value = "personas", allEntries = true)
  public Persona actualizar(Long id, PersonaDtos.CreateOrUpdatePersonaRequest req) {
    Persona p = personaRepository
      .findById(id)
      .orElseThrow(() -> new IllegalArgumentException("Persona no encontrada"));

    // Verificar que la cédula no esté en uso por otra persona
    if (
      !p.getCedula().equals(req.getCedula()) && personaRepository.existsByCedula(req.getCedula())
    ) {
      throw new IllegalArgumentException("Ya existe una persona con esa cédula");
    }

    p.setCedula(req.getCedula());
    p.setNombre(req.getNombre());
    p.setEdad(req.getEdad());
    p.setTelefono(req.getTelefono());
    p.setEmail(req.getEmail());
    p.setDireccion(req.getDireccion());
    p.setContactoEmergencia(req.getContactoEmergencia());
    return personaRepository.save(p);
  }

  public Persona obtenerPorId(Long id) {
    return personaRepository
      .findById(id)
      .orElseThrow(() -> new IllegalArgumentException("Persona no encontrada"));
  }

  public boolean existePorCedula(String cedula) {
    return personaRepository.existsByCedula(cedula);
  }

  public boolean existePorEmail(String email) {
    return personaRepository.existsByEmail(email);
  }

  public List<Persona> buscar(String cedula, String nombre) {
    return personaRepository.buscar(cedula, nombre);
  }

public List<Persona> buscarPorTermino(String termino) {
    if (termino == null || termino.trim().isEmpty()) {
        return listar();
    }
    return personaRepository.buscarPorTermino(termino.trim());
}
}
