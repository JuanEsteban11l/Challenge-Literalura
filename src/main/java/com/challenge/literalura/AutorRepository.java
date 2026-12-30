package com.challenge.literalura;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;

public interface AutorRepository extends JpaRepository<Autor, Long> {
    Optional<Autor> findFirstByNombre(String nombre);

    // Estaba vivo si ya había nacido y todavía no había muerto (o no se conoce el año de su muerte).
    @Query("""
            SELECT a FROM Autor a
            WHERE a.anioNacimiento <= :anio
              AND (a.anioMuerte IS NULL OR a.anioMuerte >= :anio)
            ORDER BY a.nombre
            """)
    List<Autor> buscarVivosEn(int anio);
}
