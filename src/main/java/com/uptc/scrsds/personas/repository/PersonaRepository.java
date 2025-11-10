package com.uptc.scrsds.personas.repository;

import com.uptc.scrsds.personas.domain.Persona;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PersonaRepository extends JpaRepository<Persona, Long> {
    
    Optional<Persona> findByCedula(String cedula);
    
    boolean existsByCedula(String cedula);
    
    boolean existsByEmail(String email);

    @Query("SELECT p FROM Persona p WHERE " +
           "(:cedula IS NULL OR p.cedula = :cedula) AND " +
           "(:nombre IS NULL OR LOWER(p.nombre) LIKE LOWER(CONCAT('%', :nombre, '%')))")
    List<Persona> buscar(@Param("cedula") String cedula, @Param("nombre") String nombre);

    @Query("SELECT p FROM Persona p WHERE " +
           "LOWER(p.cedula) LIKE LOWER(CONCAT('%', :termino, '%')) OR " +
           "LOWER(p.nombre) LIKE LOWER(CONCAT('%', :termino, '%')) OR " +
           "LOWER(COALESCE(p.email, '')) LIKE LOWER(CONCAT('%', :termino, '%')) OR " +
           "LOWER(COALESCE(p.telefono, '')) LIKE LOWER(CONCAT('%', :termino, '%')) OR " +
           "LOWER(COALESCE(p.direccion, '')) LIKE LOWER(CONCAT('%', :termino, '%')) OR " +
           "LOWER(COALESCE(p.contactoEmergencia, '')) LIKE LOWER(CONCAT('%', :termino, '%'))")
    List<Persona> buscarPorTermino(@Param("termino") String termino);
}
