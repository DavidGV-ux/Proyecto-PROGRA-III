package com.uptc.scrsds.casos.repository;

import com.uptc.scrsds.casos.domain.Caso;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CasoRepository extends JpaRepository<Caso, Long> {
    
    // Métodos básicos de búsqueda
    List<Caso> findByEstadoActual(String estadoActual);
    
    // CORREGIDO: Usar JOIN en lugar de buscar por personaId directamente
    @Query("SELECT c FROM Caso c WHERE c.persona.id = :personaId")
    List<Caso> findByPersonaId(@Param("personaId") Long personaId);
    
    // Búsqueda por atributos de Persona (via JOIN)
    @Query("SELECT c FROM Caso c JOIN c.persona p WHERE LOWER(p.nombre) LIKE LOWER(CONCAT('%', :nombrePersona, '%'))")
    List<Caso> findByNombrePersonaContainingIgnoreCase(@Param("nombrePersona") String nombrePersona);
    
    @Query("SELECT c FROM Caso c JOIN c.persona p WHERE LOWER(p.direccion) LIKE LOWER(CONCAT('%', :direccion, '%'))")
    List<Caso> findByDireccionContainingIgnoreCase(@Param("direccion") String direccion);
    
    // Búsqueda por condición de vulnerabilidad
    List<Caso> findByCondicionVulnerabilidadContainingIgnoreCase(String condicion);
    
    // Búsqueda por rango de fechas
    List<Caso> findByFechaCreacionBetween(LocalDateTime inicio, LocalDateTime fin);
    
    // Búsqueda combinada: estado + fechas
    List<Caso> findByEstadoActualAndFechaCreacionBetween(
        String estadoActual,
        LocalDateTime inicio,
        LocalDateTime fin
    );
    
    // Búsqueda combinada: dirección + fechas (via JOIN)
    @Query("SELECT c FROM Caso c JOIN c.persona p WHERE " +
           "LOWER(p.direccion) LIKE LOWER(CONCAT('%', :direccion, '%')) AND " +
           "c.fechaCreacion BETWEEN :inicio AND :fin")
    List<Caso> findByDireccionContainingIgnoreCaseAndFechaCreacionBetween(
        @Param("direccion") String direccion,
        @Param("inicio") LocalDateTime inicio,
        @Param("fin") LocalDateTime fin
    );
    
    // Búsqueda combinada: estado + dirección (via JOIN)
    @Query("SELECT c FROM Caso c JOIN c.persona p WHERE " +
           "c.estadoActual = :estado AND " +
           "LOWER(p.direccion) LIKE LOWER(CONCAT('%', :direccion, '%'))")
    List<Caso> findByEstadoActualAndDireccionContainingIgnoreCase(
        @Param("estado") String estado,
        @Param("direccion") String direccion
    );
    
    // Reportes estadísticos
    @Query("SELECT c.estadoActual as estado, count(c) as total FROM Caso c GROUP BY c.estadoActual")
    List<Object[]> conteoPorEstado();

    @Query("SELECT YEAR(c.fechaCreacion) as anio, MONTH(c.fechaCreacion) as mes, count(c) as total " +
           "FROM Caso c GROUP BY YEAR(c.fechaCreacion), MONTH(c.fechaCreacion) ORDER BY anio, mes")
    List<Object[]> conteoPorMes();
}
