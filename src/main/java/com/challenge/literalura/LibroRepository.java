package com.challenge.literalura;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface LibroRepository extends JpaRepository<Libro, Long> {
    List<Libro> findAllByIdioma(String idioma);

    Optional<Libro> findFirstByTituloAndAutor(String titulo, Autor autor);
}
