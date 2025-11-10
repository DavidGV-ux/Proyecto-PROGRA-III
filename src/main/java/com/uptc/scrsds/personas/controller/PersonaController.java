package com.uptc.scrsds.personas.controller;

import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.uptc.scrsds.personas.domain.Persona;
import com.uptc.scrsds.personas.dto.PersonaDtos;
import com.uptc.scrsds.personas.service.PersonaService;

import java.util.List;

@RestController
@RequestMapping(path = "/personas", produces = MediaType.APPLICATION_JSON_VALUE)
@CrossOrigin(origins = "*")
public class PersonaController {
    
    private final PersonaService personaService;

    public PersonaController(PersonaService personaService) {
        this.personaService = personaService;
    }

    @GetMapping("/listar")
    @PreAuthorize("hasAnyRole('ADMIN','OPERADOR','VISUALIZADOR')")
    public List<Persona> listar() {
        return personaService.listar();
    }

    @GetMapping("/buscar")
    @PreAuthorize("hasAnyRole('ADMIN','OPERADOR','VISUALIZADOR')")
    public List<Persona> buscar(
            @RequestParam(required = false) String cedula,
            @RequestParam(required = false) String nombre) {
        return personaService.buscar(cedula, nombre);
    }

    @GetMapping("/buscar-termino")
    @PreAuthorize("hasAnyRole('ADMIN','OPERADOR','VISUALIZADOR')")
    public List<Persona> buscarPorTermino(@RequestParam String termino) {
        return personaService.buscarPorTermino(termino);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','OPERADOR','VISUALIZADOR')")
    public Persona obtenerPorId(@PathVariable Long id) {
        return personaService.obtenerPorId(id);
    }

    @PostMapping(path = "/crear", consumes = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasAnyRole('ADMIN','OPERADOR')")
    public Persona crear(@Valid @RequestBody PersonaDtos.CreateOrUpdatePersonaRequest req) {
        return personaService.crear(req);
    }

    @PutMapping(path = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasAnyRole('ADMIN','OPERADOR')")
    public Persona actualizar(
            @PathVariable Long id,
            @Valid @RequestBody PersonaDtos.CreateOrUpdatePersonaRequest req) {
        return personaService.actualizar(id, req);
    }
}
