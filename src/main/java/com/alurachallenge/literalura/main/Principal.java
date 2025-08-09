package com.alurachallenge.literalura.main;

import com.alurachallenge.literalura.dto.GutendexResponseDTO;
import com.alurachallenge.literalura.dto.LibroDTO;
import com.alurachallenge.literalura.model.Autor;
import com.alurachallenge.literalura.model.Libro;
import com.alurachallenge.literalura.service.AutorService;
import com.alurachallenge.literalura.service.ConsumoAPI;
import com.alurachallenge.literalura.service.ConvierteDatos;
import com.alurachallenge.literalura.service.LibroService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.InputMismatchException;
import java.util.List;
import java.util.Scanner;
import java.util.stream.Collectors;

// @Component le dice a Spring que gestione esta clase como un "bean".
// CommandLineRunner: Indica que esta clase debe ejecutar su método 'run'
// tan pronto como la aplicación Spring Boot haya arrancado por completo.
@Component
public class Principal implements CommandLineRunner {

    // Atributos para interactuar con el usuario y otros servicios
    private Scanner teclado = new Scanner(System.in);
    private ConsumoAPI consumoAPI = new ConsumoAPI(); // Instancia para hacer llamadas a la API
    private ConvierteDatos conversor = new ConvierteDatos(); // Instancia para convertir JSON a objetos Java
    private LibroService libroService; // Servicio para la lógica de negocio de libros
    private AutorService autorService; // Servicio para la lógica de negocio de autores

    // URL base de la API de Gutendex para búsquedas de libros
    private static final String URL_BASE = "https://gutendex.com/books/?search=";

    // Constructor para la inyección de dependencias de los servicios.
    // Spring detecta @Autowired automáticamente en constructores con una única implementación.
    public Principal(LibroService libroService, AutorService autorService) {
        this.libroService = libroService;
        this.autorService = autorService;
    }

    // El método 'run' se ejecuta una vez que la aplicación Spring Boot está lista.
    @Override
    public void run(String... args) throws Exception {
        mostrarMenu(); // Llama al método que muestra el menú principal
    }

    // Método principal que muestra el menú de opciones y gestiona la interacción del usuario.
    public void mostrarMenu() {
        var opcion = -1; // Variable para almacenar la opción elegida por el usuario.

        while (opcion != 0) { // El bucle continúa hasta que el usuario elija "0" para salir.
            var menu = """
                    --------------------------------------------
                    Elija la opción a través de su número:
                    1 - Buscar libro por título y registrarlo
                    2 - Listar libros registrados
                    3 - Listar autores registrados
                    4 - Listar autores vivos en un determinado año
                    5 - Listar libros por idioma
                    0 - Salir
                    --------------------------------------------
                    """;
            System.out.println(menu);

            try {
                opcion = Integer.parseInt(teclado.nextLine()); // Lee la opción del usuario como un número.
            } catch (NumberFormatException e) {
                // Captura la excepción si el usuario no ingresa un número.
                System.out.println("Opción inválida: Por favor, ingrese un número.");
                continue; // Vuelve a mostrar el menú.
            }

            switch (opcion) { // Ejecuta la acción según la opción elegida.
                case 1:
                    buscarLibroDesdeAPI(); // Llama a la función para buscar y guardar un libro.
                    break;
                case 2:
                    listarLibrosRegistrados(); // Llama a la función para listar todos los libros.
                    break;
                case 3:
                    listarAutoresRegistrados(); // Llama a la función para listar todos los autores.
                    break;
                case 4:
                    listarAutoresVivosPorAnio(); // Llama a la función para buscar autores vivos en un año.
                    break;
                case 5:
                    listarLibrosPorIdioma(); // Llama a la función para buscar libros por idioma.
                    break;
                case 0:
                    System.out.println("Cerrando la aplicación. ¡Hasta pronto!");
                    break;
                default:
                    System.out.println("Opción no reconocida. Intente de nuevo.");
                    break;
            }
        }
        teclado.close(); // Cierra el Scanner al salir del programa.
    }

    // **************** Funcionalidades del Menú ****************

    private void buscarLibroDesdeAPI() {
        System.out.println("Ingrese el título del libro a buscar:");
        String tituloBusqueda = teclado.nextLine().trim(); // Lee el título y elimina espacios extra.

        // Construye la URL completa para la API de Gutendex.
        // Reemplazamos los espacios por "+" para una búsqueda correcta en la URL.
        String url = URL_BASE + tituloBusqueda.replace(" ", "+");

        try {
            String json = consumoAPI.obtenerDatos(url); // Obtiene la respuesta JSON de la API.
            GutendexResponseDTO respuesta = conversor.obtenerDatos(json, GutendexResponseDTO.class); // Convierte el JSON a nuestro DTO de respuesta.

            if (respuesta.resultados().isEmpty()) { // Si la lista de resultados está vacía, no se encontró el libro.
                System.out.println("No se encontraron libros con el título '" + tituloBusqueda + "'.");
            } else {
                // Tomamos el primer libro de la lista de resultados.
                LibroDTO libroEncontrado = respuesta.resultados().get(0);
                libroService.guardarLibro(libroEncontrado); // Llamamos al servicio para guardar el libro.
            }
        } catch (RuntimeException e) {
            // Captura errores durante la comunicación o procesamiento de la API.
            System.out.println("Error al buscar libro: " + e.getMessage());
        }
    }

    private void listarLibrosRegistrados() {
        List<Libro> libros = libroService.listarLibrosRegistrados(); // Obtiene todos los libros de la BD.
        if (libros.isEmpty()) {
            System.out.println("No hay libros registrados aún.");
        } else {
            System.out.println("--- Libros Registrados ---");
            // Itera sobre la lista de libros y los imprime.
            libros.forEach(l -> System.out.printf(
                    "Título: %s | Autor: %s | Idioma: %s | Descargas: %d\n",
                    l.getTitulo(),
                    l.getAutor() != null ? l.getAutor().getNombre() : "Desconocido",
                    l.getIdioma(),
                    l.getNumeroDeDescargas()
            ));
            System.out.println("-------------------------");
        }
    }

    private void listarAutoresRegistrados() {
        List<Autor> autores = autorService.listarAutores(); // Obtiene todos los autores de la BD.
        if (autores.isEmpty()) {
            System.out.println("No hay autores registrados aún.");
        } else {
            System.out.println("--- Autores Registrados ---");
            // Itera y muestra la información básica del autor.
            autores.forEach(a -> System.out.printf(
                    "Nombre: %s | Nacimiento: %d | Fallecimiento: %d\n",
                    a.getNombre(),
                    a.getAnioNacimiento() != null ? a.getAnioNacimiento() : 0,
                    a.getAnioFallecimiento() != null ? a.getAnioFallecimiento() : 0
            ));
            System.out.println("-------------------------");
        }
    }

    private void listarAutoresVivosPorAnio() {
        System.out.println("Ingrese el año para buscar autores vivos:");
        int anio;
        try {
            anio = Integer.parseInt(teclado.nextLine()); // Lee el año ingresado.
        } catch (NumberFormatException e) {
            System.out.println("Año inválido: Por favor, ingrese un número.");
            return;
        }

        // Llama al servicio con la consulta JPQL personalizada.
        List<Autor> autoresVivos = autorService.findAutoresVivosEnAnio(anio);

        if (autoresVivos.isEmpty()) {
            System.out.println("No se encontraron autores vivos en el año " + anio + ".");
        } else {
            System.out.println("--- Autores Vivos en el año " + anio + " ---");
            autoresVivos.forEach(a -> System.out.printf(
                    "Nombre: %s | Nacimiento: %d | Fallecimiento: %d\n",
                    a.getNombre(),
                    a.getAnioNacimiento() != null ? a.getAnioNacimiento() : 0,
                    a.getAnioFallecimiento() != null ? a.getAnioFallecimiento() : 0
            ));
            System.out.println("------------------------------------");
        }
    }

    private void listarLibrosPorIdioma() {
        System.out.println("""
                --- Idiomas Disponibles ---
                es - Español
                en - Inglés
                fr - Francés
                pt - Portugués
                ---------------------------
                Ingrese el código del idioma:
                """);
        String idioma = teclado.nextLine().trim().toLowerCase(); // Lee el idioma y lo normaliza.

        List<Libro> librosPorIdioma = libroService.listarPorIdioma(idioma);

        if (librosPorIdioma.isEmpty()) {
            System.out.println("No se encontraron libros registrados en el idioma '" + idioma + "'.");
        } else {
            System.out.println("--- Libros en idioma " + idioma.toUpperCase() + " ---");
            librosPorIdioma.forEach(l -> System.out.printf(
                    "Título: %s | Autor: %s | Descargas: %d\n",
                    l.getTitulo(),
                    l.getAutor() != null ? l.getAutor().getNombre() : "Desconocido",
                    l.getNumeroDeDescargas()
            ));
            System.out.println("------------------------------------");
        }
    }
}