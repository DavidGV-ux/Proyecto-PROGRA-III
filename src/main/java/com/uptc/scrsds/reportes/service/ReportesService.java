package com.uptc.scrsds.reportes.service;

import com.uptc.scrsds.casos.repository.CasoRepository;
import com.uptc.scrsds.reportes.dto.ReportesDtos;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReportesService {
    private final CasoRepository casoRepository;

    public ReportesService(CasoRepository casoRepository) { this.casoRepository = casoRepository; }

    @Cacheable("reporte_conteo_estado")
    public List<ReportesDtos.ConteoPorEstado> conteoPorEstado() {
        return casoRepository.conteoPorEstado().stream()
                .map(r -> new ReportesDtos.ConteoPorEstado((String) r[0], (Long) r[1]))
                .collect(Collectors.toList());
    }

    @Cacheable("reporte_conteo_mes")
    public List<ReportesDtos.ConteoPorMes> conteoPorMes() {
        return casoRepository.conteoPorMes().stream()
                .map(r -> new ReportesDtos.ConteoPorMes(((Number) r[0]).intValue(), ((Number) r[1]).intValue(), (Long) r[2]))
                .collect(Collectors.toList());
    }
}


