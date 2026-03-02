package com.alura.literalura.repository;

import com.alura.literalura.model.Autor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;

public interface AutorRepository extends JpaRepository<Autor, Long> {

    Optional<Autor> findByNombreContainingIgnoreCase(String nombre);

    // Autores vivos en un año dado: nacieron antes o en ese año y murieron después o no han muerto
    @Query("SELECT a FROM Autor a WHERE a.anioNacimiento <= :anio AND (a.anioFallecimiento IS NULL OR a.anioFallecimiento > :anio)")
    List<Autor> findAutoresVivosEnAnio(Integer anio);

    List<Autor> findByNombreContainingIgnoreCase(String nombre);

    @Query("SELECT a FROM Autor a WHERE a.anioNacimiento >= :anioInicio AND a.anioNacimiento <= :anioFin")
    List<Autor> findByAnioNacimientoBetween(Integer anioInicio, Integer anioFin);
}
