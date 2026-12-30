package com.challenge.literalura;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class LibroService {

    private static final GutendexAuthor AUTOR_DESCONOCIDO = new GutendexAuthor("Desconocido", null, null);

    @Autowired
    private LibroRepository libroRepository;

    @Autowired
    private AutorRepository autorRepository;

    // Guarda el libro y su autor. Si ya estaban registrados, no los repite.
    @Transactional
    public Libro guardar(GutendexBook datos) {
        GutendexAuthor datosAutor = datos.getAuthors().isEmpty() ? AUTOR_DESCONOCIDO : datos.getAuthors().get(0);

        Autor autor = autorRepository.findFirstByNombre(datosAutor.name())
                .orElseGet(() -> autorRepository.save(crearAutor(datosAutor)));

        return libroRepository.findFirstByTituloAndAutor(datos.getTitle(), autor)
                .orElseGet(() -> libroRepository.save(crearLibro(datos, autor)));
    }

    public List<Libro> listarLibros() {
        return libroRepository.findAll();
    }

    public List<Libro> listarLibrosPorIdioma(String idioma) {
        return libroRepository.findAllByIdioma(idioma.trim().toLowerCase());
    }

    private Autor crearAutor(GutendexAuthor datos) {
        Autor autor = new Autor();
        autor.setNombre(datos.name());
        autor.setAnioNacimiento(datos.birthYear());
        autor.setAnioMuerte(datos.deathYear());
        return autor;
    }

    private Libro crearLibro(GutendexBook datos, Autor autor) {
        Libro libro = new Libro();
        libro.setTitulo(datos.getTitle());
        libro.setIdioma(datos.getLanguages().isEmpty() ? "desconocido" : datos.getLanguages().get(0));
        libro.setAutor(autor);
        return libro;
    }
}
