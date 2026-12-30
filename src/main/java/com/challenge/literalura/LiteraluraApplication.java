package com.challenge.literalura;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.client.RestClientException;

import java.util.List;
import java.util.Scanner;

@SpringBootApplication
public class LiteraluraApplication {

	@Autowired
	private GutendexService gutendexService;

	@Autowired
	private LibroService libroService;

	@Autowired
	private AutorService autorService;

	public static void main(String[] args) {
		try (var contexto = SpringApplication.run(LiteraluraApplication.class, args)) {
			contexto.getBean(LiteraluraApplication.class).run();
		}
	}

	public void run() {
		Scanner scanner = new Scanner(System.in);
		int opcion;

		do {
			System.out.println("\nElija la opción a través de su número:");
			System.out.println("1- Buscar libro por título en Gutendex (API) y guardarlo");
			System.out.println("2- Listar libros registrados (Base de datos)");
			System.out.println("3- Listar autores registrados (Base de datos)");
			System.out.println("4- Listar autores vivos en un determinado año (Base de datos)");
			System.out.println("5- Listar libros por idioma (Base de datos)");
			System.out.println("0- Salir");
			System.out.print("\nIngrese una opción: ");

			opcion = leerNumero(scanner);

			switch (opcion) {
				case 1:
					System.out.print("\nIngrese el nombre del libro que desea buscar: ");
					buscarYGuardar(scanner.nextLine());
					break;
				case 2:
					mostrarLibros(libroService.listarLibros());
					break;
				case 3:
					mostrarAutores(autorService.listarAutores());
					break;
				case 4:
					System.out.print("\nIngrese el año para filtrar autores vivos: ");
					mostrarAutores(autorService.listarAutoresVivos(leerNumero(scanner)));
					break;
				case 5:
					System.out.print("\nIngrese el idioma para listar libros (es, en, fr, pt...): ");
					mostrarLibros(libroService.listarLibrosPorIdioma(scanner.nextLine()));
					break;
				case 0:
					System.out.println("\n¡Saliendo del programa!");
					break;
				default:
					System.out.println("\nOpción no válida. Inténtelo de nuevo.");
			}
		} while (opcion != 0);
	}

	private void buscarYGuardar(String titulo) {
		System.out.println("\nBuscando en Gutendex, puede tardar hasta un minuto...");
		try {
			gutendexService.buscarLibroPorTitulo(titulo).ifPresentOrElse(
					encontrado -> {
						Libro libro = libroService.guardar(encontrado);
						System.out.println("\nLibro registrado: " + describir(libro));
					},
					() -> System.out.println("\nNo se encontraron libros con el título: " + titulo));
		} catch (RestClientException e) {
			System.out.println("\nNo se pudo consultar Gutendex. Inténtelo de nuevo en unos minutos. Detalle: " + e.getMessage());
		}
	}

	private void mostrarLibros(List<Libro> libros) {
		if (libros.isEmpty()) {
			System.out.println("\nNo hay libros para mostrar.");
		}
		libros.forEach(libro -> System.out.println("- " + describir(libro)));
	}

	private void mostrarAutores(List<Autor> autores) {
		if (autores.isEmpty()) {
			System.out.println("\nNo hay autores para mostrar.");
		}
		autores.forEach(autor -> System.out.println("- " + autor.getNombre()
				+ " (" + anio(autor.getAnioNacimiento()) + " - " + anio(autor.getAnioMuerte()) + ")"));
	}

	private String describir(Libro libro) {
		return libro.getTitulo() + " (Autor: " + libro.getAutor().getNombre() + ", idioma: " + libro.getIdioma() + ")";
	}

	private String anio(Integer valor) {
		return valor == null ? "?" : valor.toString();
	}

	// Lee la línea completa: si el usuario escribe letras, devuelve -1 en vez de cerrar el programa.
	private int leerNumero(Scanner scanner) {
		try {
			return Integer.parseInt(scanner.nextLine().trim());
		} catch (NumberFormatException e) {
			return -1;
		}
	}
}
