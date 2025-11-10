package com.uptc.scrsds.reportes.controller;

import com.uptc.scrsds.core.web.ApiResponse;
import com.uptc.scrsds.reportes.dto.ReportesDtos;
import com.uptc.scrsds.reportes.service.ReportesService;

import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(path = "/reportes", produces = MediaType.APPLICATION_JSON_VALUE)
@CrossOrigin(origins = "*")
@PreAuthorize("hasAnyRole('ADMIN','OPERADOR','VISUALIZADOR')")
public class ReportesController {
    private final ReportesService reportesService;

    public ReportesController(ReportesService reportesService) { this.reportesService = reportesService; }

    @GetMapping("/casos-por-estado")
    public ApiResponse<List<ReportesDtos.ConteoPorEstado>> casosPorEstado() { return ApiResponse.ok(reportesService.conteoPorEstado()); }

    @GetMapping("/casos-por-mes")
    public ApiResponse<List<ReportesDtos.ConteoPorMes>> casosPorMes() { return ApiResponse.ok(reportesService.conteoPorMes()); }
}


