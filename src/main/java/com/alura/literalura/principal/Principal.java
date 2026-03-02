package com.alura.literalura.principal;

import com.alura.literalura.repository.AutorRepository;
import com.alura.literalura.repository.LibroRepository;
import com.alura.literalura.service.ConsumoAPI;
import com.alura.literalura.service.ConvierteDatos;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

@Component
public class Principal {

    private static final String URL_BASE = "https://gutendex.com/books/";
    private final Scanner teclado = new Scanner(System.in);

    @Autowired
    private ConsumoAPI consumoAPI;
    @Autowired
    private ConvierteDatos conversor;
    @Autowired
    private LibroRepository libroRepository;
    @Autowired
    private AutorRepository autorRepository;

    public void muestraElMenu() {
        int opcion = -1;
        while (opcion != 0) {
            String menu = """
                    \n==============================
                         LiterAlura - Menú
                    ==============================
                    1  - Buscar libro por título
                    2  - Listar libros registrados
                    3  - Listar autores registrados
                    4  - Listar autores vivos en un determinado año
                    5  - Listar libros por idioma
                    6  - Top 10 libros más descargados
                    7  - Estadísticas de descargas
                    8  - Buscar autor por nombre
                    0  - Salir
                    ==============================
                    Elige una opción:""";
            System.out.print(menu);

            try {
                opcion = Integer.parseInt(teclado.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("⚠ Ingresa un número válido.");
                continue;
            }

            switch (opcion) {
                case 1 -> buscarLibroPorTitulo();
                case 2 -> listarLibrosRegistrados();
                case 3 -> listarAutoresRegistrados();
                case 4 -> listarAutoresVivosEnAnio();
                case 5 -> listarLibrosPorIdioma();
                case 6 -> top10LibrosMasDescargados();
                case 7 -> estadisticasDescargas();
                case 8 -> buscarAutorPorNombre();
                case 0 -> System.out.println("\n👋 ¡Hasta luego!");
                default -> System.out.println("⚠ Opción no válida. Intenta de nuevo.");
            }
        }
    }

    // ── 1. Buscar libro por título ──────────────────────────────────────────
    private void buscarLibroPorTitulo() {
        System.out.print("\nIngresa el nombre del libro que deseas buscar: ");
        String nombreLibro = teclado.nextLine().trim();
        if (nombreLibro.isEmpty()) {
            System.out.println("⚠ El nombre no puede estar vacío.");
            return;
        }

        // Verificar si ya está en la BD
        Optional<Libro> libroExistente = libroRepository.findByTituloContainingIgnoreCase(nombreLibro);
        if (libroExistente.isPresent()) {
            System.out.println("\n✔ Libro ya registrado en la base de datos:");
            System.out.println(libroExistente.get());
            return;
        }

        // Consultar la API
        String url = URL_BASE + "?search=" + nombreLibro.replace(" ", "%20");
        String json = consumoAPI.obtenerDatos(url);
        DatosRespuesta respuesta = conversor.obtenerDatos(json, DatosRespuesta.class);

        if (respuesta.resultados().isEmpty()) {
            System.out.println("❌ Libro no encontrado en la API.");
            return;
        }

        DatosLibro datosLibro = respuesta.resultados().get(0);
        Libro libro = new Libro(datosLibro);

        // Autor
        if (!datosLibro.autores().isEmpty()) {
            DatosAutor datosAutor = datosLibro.autores().get(0);
            Autor autor = autorRepository.findByNombreContainingIgnoreCase(datosAutor.nombre())
                    .orElse(new Autor(datosAutor));
            autor.getLibros().add(libro);
            libro.setAutor(autor);
        }

        libroRepository.save(libro);
        System.out.println("\n✔ Libro guardado exitosamente:");
        System.out.println(libro);
    }

    // ── 2. Listar libros registrados ────────────────────────────────────────
    private void listarLibrosRegistrados() {
        List<Libro> libros = libroRepository.findAll();
        if (libros.isEmpty()) {
            System.out.println("\n📚 No hay libros registrados aún.");
            return;
        }
        System.out.println("\n📚 Libros registrados (" + libros.size() + "):");
        libros.forEach(System.out::println);
    }

    // ── 3. Listar autores registrados ───────────────────────────────────────
    private void listarAutoresRegistrados() {
        List<Autor> autores = autorRepository.findAll();
        if (autores.isEmpty()) {
            System.out.println("\n✍ No hay autores registrados aún.");
            return;
        }
        System.out.println("\n✍ Autores registrados (" + autores.size() + "):");
        autores.forEach(a -> {
            System.out.println(a);
            String libros = a.getLibros().stream()
                    .map(Libro::getTitulo)
                    .collect(Collectors.joining(", "));
            System.out.println("Libros: [" + libros + "]");
        });
    }

    // ── 4. Listar autores vivos en un año ───────────────────────────────────
    private void listarAutoresVivosEnAnio() {
        System.out.print("\nIngresa el año para consultar autores vivos: ");
        try {
            int anio = Integer.parseInt(teclado.nextLine().trim());
            List<Autor> autores = autorRepository.findAutoresVivosEnAnio(anio);
            if (autores.isEmpty()) {
                System.out.println("❌ No se encontraron autores vivos en el año " + anio);
            } else {
                System.out.println("\n✍ Autores vivos en " + anio + ":");
                autores.forEach(System.out::println);
            }
        } catch (NumberFormatException e) {
            System.out.println("⚠ Ingresa un año válido (número entero).");
        }
    }

    // ── 5. Listar libros por idioma ─────────────────────────────────────────
    private void listarLibrosPorIdioma() {
        String menuIdiomas = """
                \nSelecciona el idioma:
                en - Inglés
                es - Español
                fr - Francés
                pt - Portugués
                de - Alemán
                Ingresa el código del idioma:""";
        System.out.print(menuIdiomas);
        String idioma = teclado.nextLine().trim().toLowerCase();

        List<Libro> libros = libroRepository.findByIdioma(idioma);
        long cantidad = libroRepository.countByIdioma(idioma);

        if (libros.isEmpty()) {
            System.out.println("❌ No hay libros registrados en ese idioma.");
        } else {
            System.out.println("\n📚 Libros en idioma '" + idioma + "' (" + cantidad + " registrados):");
            libros.forEach(System.out::println);
        }
    }

    // ── 6. Top 10 libros más descargados ────────────────────────────────────
    private void top10LibrosMasDescargados() {
        List<Libro> top10 = libroRepository.findTop10ByOrderByNumeroDescargasDesc();
        if (top10.isEmpty()) {
            System.out.println("\n📊 No hay libros registrados aún.");
            return;
        }
        System.out.println("\n🏆 Top 10 libros más descargados:");
        for (int i = 0; i < top10.size(); i++) {
            Libro l = top10.get(i);
            System.out.printf("%2d. %s - %.0f descargas%n", i + 1, l.getTitulo(), l.getNumeroDescargas());
        }
    }

    // ── 7. Estadísticas de descargas ────────────────────────────────────────
    private void estadisticasDescargas() {
        List<Libro> libros = libroRepository.findAll();
        if (libros.isEmpty()) {
            System.out.println("\n📊 No hay datos suficientes para estadísticas.");
            return;
        }
        DoubleSummaryStatistics stats = libros.stream()
                .mapToDouble(Libro::getNumeroDescargas)
                .summaryStatistics();
        System.out.println("\n📊 Estadísticas de descargas:");
        System.out.printf("  Total de libros  : %d%n", stats.getCount());
        System.out.printf("  Promedio          : %.2f%n", stats.getAverage());
        System.out.printf("  Máximo            : %.0f%n", stats.getMax());
        System.out.printf("  Mínimo            : %.0f%n", stats.getMin());
        System.out.printf("  Total descargas   : %.0f%n", stats.getSum());
    }

    // ── 8. Buscar autor por nombre ──────────────────────────────────────────
    private void buscarAutorPorNombre() {
        System.out.print("\nIngresa el nombre del autor a buscar: ");
        String nombre = teclado.nextLine().trim();
        if (nombre.isEmpty()) {
            System.out.println("⚠ El nombre no puede estar vacío.");
            return;
        }
        List<Autor> autores = autorRepository.findByNombreContainingIgnoreCase(nombre);
        if (autores.isEmpty()) {
            System.out.println("❌ No se encontró ningún autor con ese nombre en la base de datos.");
        } else {
            autores.forEach(System.out::println);
        }
    }
}
