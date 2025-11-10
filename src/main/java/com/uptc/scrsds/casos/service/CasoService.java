package com.uptc.scrsds.casos.service;

import com.uptc.scrsds.casos.domain.Caso;
import com.uptc.scrsds.casos.dto.CasoDtos;
import com.uptc.scrsds.casos.repository.CasoRepository;
import com.uptc.scrsds.personas.domain.Persona;
import com.uptc.scrsds.personas.repository.PersonaRepository;
import java.time.LocalDateTime;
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
public class CasoService {

  private static final Logger logger = LoggerFactory.getLogger(CasoService.class);
  private final CasoRepository casoRepository;
  private final PersonaRepository personaRepository;

  public CasoService(CasoRepository casoRepository, PersonaRepository personaRepository) {
    this.casoRepository = casoRepository;
    this.personaRepository = personaRepository;
  }

  @Cacheable("casos")
  public List<Caso> listar() {
    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    String username = auth != null ? auth.getName() : "anon";
    logger.info("El usuario {} accedió al servicio de listado de casos", username);
    return casoRepository.findAll();
  }

  public Caso obtenerPorId(Long id) {
    return casoRepository
      .findById(id)
      .orElseThrow(() -> new IllegalArgumentException("Caso no encontrado con id: " + id));
  }

  public List<Caso> listarPorEstado(String estado) {
    return casoRepository.findByEstadoActual(estado);
  }

  public List<Caso> listarPorPersona(String nombrePersona) {
    return casoRepository.findByNombrePersonaContainingIgnoreCase(nombrePersona);
  }

  public List<Caso> listarPorDireccion(String direccion) {
    return casoRepository.findByDireccionContainingIgnoreCase(direccion);
  }

  public List<Caso> listarPorCondicion(String condicion) {
    return casoRepository.findByCondicionVulnerabilidadContainingIgnoreCase(condicion);
  }

  public List<Caso> listarPorRango(LocalDateTime inicio, LocalDateTime fin) {
    return casoRepository.findByFechaCreacionBetween(inicio, fin);
  }

  public List<Caso> listarCombinado(
    String estado,
    String ubicacion,
    LocalDateTime inicio,
    LocalDateTime fin
  ) {
    // Si se especifican fechas
    if (inicio != null && fin != null) {
      if (estado != null && ubicacion != null) {
        // No hay método específico para estado + ubicacion + fechas, usar filtrado secuencial
        return casoRepository
          .findByEstadoActualAndFechaCreacionBetween(estado, inicio, fin)
          .stream()
          .filter(c -> c.getDireccion().toLowerCase().contains(ubicacion.toLowerCase()))
          .toList();
      }
      if (estado != null) {
        return casoRepository.findByEstadoActualAndFechaCreacionBetween(estado, inicio, fin);
      }
      if (ubicacion != null) {
        return casoRepository.findByDireccionContainingIgnoreCaseAndFechaCreacionBetween(
          ubicacion,
          inicio,
          fin
        );
      }
      return listarPorRango(inicio, fin);
   }

    // Sin fechas
    if (estado != null && ubicacion != null) {
      return casoRepository.findByEstadoActualAndDireccionContainingIgnoreCase(estado, ubicacion);
    }
    /*if (ubicacion != null) {
      return listarPorDireccion(ubicacion);
    }*/
    if (estado != null) {
      return listarPorEstado(estado);
    }

    return listar();
  }

  @Transactional
  @CacheEvict(value = "casos", allEntries = true)
  public Caso crear(CasoDtos.CreateCasoRequest req) {
    validarEstado(req.getEstadoActual());

    // Buscar la persona
    Persona persona = personaRepository
      .findById(req.getPersonaId())
      .orElseThrow(() ->
        new IllegalArgumentException("Persona no encontrada con ID: " + req.getPersonaId())
      );

    Caso caso = new Caso();
    caso.setPersona(persona);
    caso.setCondicionVulnerabilidad(req.getCondicionVulnerabilidad().trim());
    caso.setEstadoActual(req.getEstadoActual().toUpperCase());
    caso.setDetallesAdicionales(
      req.getDetallesAdicionales() != null ? req.getDetallesAdicionales().trim() : null
    );
    caso.setFechaCreacion(LocalDateTime.now());

    Caso casoGuardado = casoRepository.save(caso);
    logger.info(
      "Nuevo caso creado para {} (ID: {}) por usuario {}",
      persona.getNombre(),
      persona.getId(),
      getCurrentUsername()
    );
    return casoGuardado;
  }

  @Transactional
  @CacheEvict(value = "casos", allEntries = true)
  public Caso actualizar(Long id, CasoDtos.UpdateCasoRequest req) {
    Caso caso = obtenerPorId(id);
    validarEstado(req.getEstadoActual());

    // Si se cambia de persona, validar que existe
    if (!req.getPersonaId().equals(caso.getPersonaId())) {
      Persona persona = personaRepository
        .findById(req.getPersonaId())
        .orElseThrow(() ->
          new IllegalArgumentException("Persona no encontrada con ID: " + req.getPersonaId())
        );
      caso.setPersona(persona);
    }

    caso.setCondicionVulnerabilidad(req.getCondicionVulnerabilidad().trim());
    caso.setEstadoActual(req.getEstadoActual().toUpperCase());
    caso.setDetallesAdicionales(
      req.getDetallesAdicionales() != null ? req.getDetallesAdicionales().trim() : null
    );

    Caso casoActualizado = casoRepository.save(caso);
    logger.info("Caso {} actualizado por usuario {}", id, getCurrentUsername());
    return casoActualizado;
  }

  @Transactional
  @CacheEvict(value = "casos", allEntries = true)
  public Caso actualizarEstado(Long id, String estado) {
    Caso caso = obtenerPorId(id);
    validarEstado(estado);

    String estadoAnterior = caso.getEstadoActual();
    caso.setEstadoActual(estado.toUpperCase());

    Caso casoActualizado = casoRepository.save(caso);
    logger.info(
      "Estado del caso {} cambiado de {} a {} por usuario {}",
      id,
      estadoAnterior,
      estado,
      getCurrentUsername()
    );
    return casoActualizado;
  }

  @Transactional
  @CacheEvict(value = "casos", allEntries = true)
  public void eliminar(Long id) {
    Caso caso = obtenerPorId(id);
    casoRepository.delete(caso);
    logger.info("Caso {} eliminado por usuario {}", id, getCurrentUsername());
  }

  // Métodos de validación
  private void validarEstado(String estado) {
    if (estado == null || estado.trim().isEmpty()) {
      throw new IllegalArgumentException("Estado es requerido");
    }

    String estadoUpper = estado.toUpperCase();
    if (
      !("ACTIVO".equals(estadoUpper) ||
        "EN_PROCESO".equals(estadoUpper) ||
        "EN_SEGUIMIENTO".equals(estadoUpper) ||
        "COMPLETADO".equals(estadoUpper) ||
        "SUSPENDIDO".equals(estadoUpper) ||
        "CERRADO".equals(estadoUpper))
    ) {
      throw new IllegalArgumentException(
        "Estado inválido. Estados válidos: ACTIVO, EN_PROCESO, EN_SEGUIMIENTO, COMPLETADO, SUSPENDIDO, CERRADO"
      );
    }
  }

  private String getCurrentUsername() {
    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    return auth != null ? auth.getName() : "sistema";
  }

  // Mantener compatibilidad con código existente
  public List<Caso> listarPorPersona(Long personaId) {
    // Este método se mantiene para compatibilidad, pero ahora busca por nombre
    logger.warn(
      "Método listarPorPersona(Long) deprecated. Use listarPorPersona(String) en su lugar."
    );
    return casoRepository.findByPersonaId(personaId);
  }
}
