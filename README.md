# Literalura

Catálogo de libros por consola. Busca libros en la API pública [Gutendex](https://gutendex.com/), los guarda en PostgreSQL y permite consultarlos por autor, año o idioma. Proyecto del challenge de Alura Latam.

**Tecnologías:** Java 21, Spring Boot 3, Spring Data JPA, PostgreSQL, JUnit 5.

## Menú

1. Buscar un libro por título y guardarlo
2. Listar los libros guardados
3. Listar los autores guardados
4. Listar los autores vivos en un año
5. Listar los libros por idioma

## Cómo ejecutarlo

1. Crea en PostgreSQL una base de datos vacía llamada `literalura`. Las tablas se crean solas.
2. En PowerShell, desde la carpeta del proyecto:

```powershell
$env:DB_PASSWORD = "tu_contraseña_de_postgres"
.\mvnw.cmd spring-boot:run
```

| Variable | Para qué sirve | Valor por defecto |
|---|---|---|
| `DB_PASSWORD` | Contraseña de PostgreSQL | Ninguno, es obligatoria |
| `DB_USERNAME` | Usuario | `postgres` |
| `DB_URL` | Dirección de la base de datos | `jdbc:postgresql://localhost:5432/literalura` |

## Pruebas

No necesitan PostgreSQL, porque usan una base de datos en memoria:

```powershell
.\mvnw.cmd test
```

## Cómo está organizado

| Clase | Responsabilidad |
|---|---|
| `LiteraluraApplication` | Menú: lee lo que escribe el usuario y muestra resultados |
| `GutendexService` | Consulta la API |
| `LibroService`, `AutorService` | Reglas: qué se guarda y cómo se filtra |
| `LibroRepository`, `AutorRepository` | Acceso a la base de datos |
| `Libro`, `Autor` | Tablas |
| `GutendexResponse`, `GutendexBook`, `GutendexAuthor` | Formato de los datos que envía la API |
