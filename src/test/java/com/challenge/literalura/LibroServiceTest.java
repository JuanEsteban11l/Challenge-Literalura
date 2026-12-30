package com.challenge.literalura;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Transactional // Deshace los cambios después de cada prueba
class LibroServiceTest {

	// Fragmento con el mismo formato que devuelve Gutendex.
	private static final String RESPUESTA = """
			{"count": 2, "results": [
			  {"id": 2000, "title": "Don Quijote", "languages": ["es"],
			   "authors": [{"name": "Cervantes Saavedra, Miguel de", "birth_year": 1547, "death_year": 1616}]},
			  {"id": 1, "title": "Libro sin autor", "languages": ["en"], "authors": []}
			]}
			""";

	@Autowired
	private LibroService libroService;

	@Autowired
	private AutorService autorService;

	@Test
	void guardaElLibroConSuAutor() throws Exception {
		Libro libro = libroService.guardar(leer(0));

		assertEquals("Don Quijote", libro.getTitulo());
		assertEquals("es", libro.getIdioma());
		assertEquals("Cervantes Saavedra, Miguel de", libro.getAutor().getNombre());
		assertEquals(1547, libro.getAutor().getAnioNacimiento());
	}

	@Test
	void noRepiteUnLibroYaGuardado() throws Exception {
		libroService.guardar(leer(0));
		libroService.guardar(leer(0));

		assertEquals(1, libroService.listarLibros().size());
		assertEquals(1, autorService.listarAutores().size());
	}

	@Test
	void aceptaLibrosSinAutor() throws Exception {
		assertEquals("Desconocido", libroService.guardar(leer(1)).getAutor().getNombre());
	}

	@Test
	void filtraPorIdioma() throws Exception {
		libroService.guardar(leer(0));
		libroService.guardar(leer(1));

		assertEquals(1, libroService.listarLibrosPorIdioma(" ES ").size());
		assertTrue(libroService.listarLibrosPorIdioma("fr").isEmpty());
	}

	@Test
	void encuentraAutoresVivosEnUnAnio() throws Exception {
		libroService.guardar(leer(0));

		assertTrue(autorService.listarAutoresVivos(1546).isEmpty());
		assertEquals(1, autorService.listarAutoresVivos(1547).size());
		assertEquals(1, autorService.listarAutoresVivos(1616).size());
		assertTrue(autorService.listarAutoresVivos(1617).isEmpty());
	}

	private GutendexBook leer(int posicion) throws Exception {
		return new ObjectMapper().readValue(RESPUESTA, GutendexResponse.class).getResults().get(posicion);
	}
}
