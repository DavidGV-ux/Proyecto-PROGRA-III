package com.uptc.scrsds.casos.controller;

import com.uptc.scrsds.casos.domain.Caso;
import com.uptc.scrsds.casos.dto.CasoDtos;
import com.uptc.scrsds.casos.service.CasoService;
import com.uptc.scrsds.core.web.ApiResponse;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@CrossOrigin(origins = "*")
public class CasoController {

  private final CasoService casoService;

  public CasoController(CasoService casoService) {
    this.casoService = casoService;
  }

  // GET /Lcasos - Listar todos los casos
  @GetMapping(path = "/Lcasos", produces = MediaType.APPLICATION_JSON_VALUE)
  @PreAuthorize("hasAnyRole('ADMIN','OPERADOR','VISUALIZADOR')")
  public ApiResponse<List<Caso>> listar(
    @RequestParam(required = false) String estado,
    @RequestParam(required = false) String ubicacion
  ) {
    if (estado != null || ubicacion != null) {
      return ApiResponse.ok(casoService.listarCombinado(estado, ubicacion, null, null));
    }
    return ApiResponse.ok(casoService.listar());
  }

  // GET /Lcasos/{id} - Consultar detalles de un caso específico
  @GetMapping(path = "/Lcasos/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
  @PreAuthorize("hasAnyRole('ADMIN','OPERADOR','VISUALIZADOR')")
  public ApiResponse<Caso> obtenerPorId(@PathVariable Long id) {
    return ApiResponse.ok(casoService.obtenerPorId(id));
  }

  // POST /Rcasos - Registrar un nuevo caso
  @PostMapping(
    path = "/Rcasos",
    consumes = MediaType.APPLICATION_JSON_VALUE,
    produces = MediaType.APPLICATION_JSON_VALUE
  )
  @PreAuthorize("hasAnyRole('ADMIN','OPERADOR')")
  public ApiResponse<Caso> crear(@Valid @RequestBody CasoDtos.CreateCasoRequest req) {
    return ApiResponse.ok(casoService.crear(req));
  }

  // PUT /Acasos/{id} - Actualizar información de un caso
  @PutMapping(
    path = "/Acasos/{id}",
    consumes = MediaType.APPLICATION_JSON_VALUE,
    produces = MediaType.APPLICATION_JSON_VALUE
  )
  @PreAuthorize("hasAnyRole('ADMIN','OPERADOR')")
  public ApiResponse<Caso> actualizar(
    @PathVariable Long id,
    @Valid @RequestBody CasoDtos.UpdateCasoRequest req
  ) {
    return ApiResponse.ok(casoService.actualizar(id, req));
  }

  // DELETE /Ecasos/{id} - Eliminar un caso
  @DeleteMapping(path = "/Ecasos/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
  @PreAuthorize("hasRole('ADMIN')")
  public ApiResponse<String> eliminar(@PathVariable Long id) {
    casoService.eliminar(id);
    return ApiResponse.ok("Caso eliminado exitosamente");
  }

  // Mantener endpoints adicionales para funcionalidad interna
  @GetMapping(path = "/casos/por-estado", produces = MediaType.APPLICATION_JSON_VALUE)
  @PreAuthorize("hasAnyRole('ADMIN','OPERADOR','VISUALIZADOR')")
  public ApiResponse<List<Caso>> porEstado(@RequestParam String estado) {
    return ApiResponse.ok(casoService.listarPorEstado(estado));
  }

  @GetMapping(path = "/casos/por-persona/{personaId}", produces = MediaType.APPLICATION_JSON_VALUE)
  @PreAuthorize("hasAnyRole('ADMIN','OPERADOR','VISUALIZADOR')")
  public ApiResponse<List<Caso>> porPersona(@PathVariable Long personaId) {
    return ApiResponse.ok(casoService.listarPorPersona(personaId));
  }

  @PutMapping(
    path = "/casos/{id}/estado",
    consumes = MediaType.APPLICATION_JSON_VALUE,
    produces = MediaType.APPLICATION_JSON_VALUE
  )
  @PreAuthorize("hasAnyRole('ADMIN','OPERADOR')")
  public ApiResponse<Caso> actualizarEstado(
    @PathVariable Long id,
    @Valid @RequestBody CasoDtos.UpdateEstadoRequest req
  ) {
    return ApiResponse.ok(casoService.actualizarEstado(id, req.getEstado()));
  }
}
