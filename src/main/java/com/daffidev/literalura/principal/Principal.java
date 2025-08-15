package com.daffidev.literalura.principal;

import com.daffidev.literalura.model.Author;
import com.daffidev.literalura.model.Book;
import com.daffidev.literalura.service.BookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Scanner;

@Component
public class Principal {
    
    @Autowired
    private BookService bookService;
    
    private Scanner scanner = new Scanner(System.in);
    
    public void mostrarMenu() {
        int opcion = -1;
        while (opcion != 0) {
            System.out.println("\n=== LITERATURA ALURA ===");
            System.out.println("1 - Buscar libro por título");
            System.out.println("2 - Buscar libro por autor");
            System.out.println("3 - Listar libros registrados");
            System.out.println("4 - Listar autores registrados");
            System.out.println("5 - Listar autores vivos en determinado año");
            System.out.println("6 - Listar libros por idioma");
            System.out.println("7 - Top 10 libros más descargados");
            System.out.println("8 - Estadísticas");
            System.out.println("0 - Salir");
            System.out.print("\nElija una opción: ");
            
            try {
                opcion = Integer.parseInt(scanner.nextLine());
                
                switch (opcion) {
                    case 1 -> buscarLibroPorTitulo();
                    case 2 -> buscarLibroPorAutor();
                    case 3 -> listarLibrosRegistrados();
                    case 4 -> listarAutoresRegistrados();
                    case 5 -> listarAutoresVivosEnAno();
                    case 6 -> listarLibrosPorIdioma();
                    case 7 -> mostrarTop10Libros();
                    case 8 -> mostrarEstadisticas();
                    case 0 -> System.out.println("¡Hasta luego!");
                    default -> System.out.println("Opción inválida. Intente nuevamente.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Por favor ingrese un número válido.");
            }
        }
    }
    
    private void buscarLibroPorTitulo() {
        System.out.print("Ingrese el título del libro: ");
        String titulo = scanner.nextLine();
        
        if (titulo.trim().isEmpty()) {
            System.out.println("El título no puede estar vacío.");
            return;
        }
        
        System.out.println("Buscando libros...");
        List<Book> libros = bookService.searchAndSaveBooksByTitle(titulo);
        
        if (libros.isEmpty()) {
            System.out.println("No se encontraron libros con ese título.");
        } else {
            System.out.println("\n--- LIBROS ENCONTRADOS ---");
            libros.forEach(this::mostrarLibro);
        }
    }
    
    private void buscarLibroPorAutor() {
        System.out.print("Ingrese el nombre del autor: ");
        String autor = scanner.nextLine();
        
        if (autor.trim().isEmpty()) {
            System.out.println("El nombre del autor no puede estar vacío.");
            return;
        }
        
        System.out.println("Buscando libros del autor...");
        List<Book> libros = bookService.searchAndSaveBooksByAuthor(autor);
        
        if (libros.isEmpty()) {
            System.out.println("No se encontraron libros de ese autor.");
        } else {
            System.out.println("\n--- LIBROS DEL AUTOR ---");
            libros.forEach(this::mostrarLibro);
        }
    }
    
    private void listarLibrosRegistrados() {
        List<Book> libros = bookService.getAllBooks();
        
        if (libros.isEmpty()) {
            System.out.println("No hay libros registrados en la base de datos.");
            System.out.println("Busque algunos libros primero usando las opciones 1 o 2.");
        } else {
            System.out.println("\n--- LIBROS REGISTRADOS ---");
            libros.forEach(this::mostrarLibro);
        }
    }
    
    private void listarAutoresRegistrados() {
        List<Author> autores = bookService.getAllAuthors();
        
        if (autores.isEmpty()) {
            System.out.println("No hay autores registrados en la base de datos.");
            System.out.println("Busque algunos libros primero usando las opciones 1 o 2.");
        } else {
            System.out.println("\n--- AUTORES REGISTRADOS ---");
            autores.forEach(this::mostrarAutor);
        }
    }
    
    private void listarAutoresVivosEnAno() {
        System.out.print("Ingrese el año: ");
        try {
            Integer ano = Integer.parseInt(scanner.nextLine());
            List<Author> autores = bookService.getAuthorsAliveInYear(ano);
            
            if (autores.isEmpty()) {
                System.out.println("No se encontraron autores vivos en el año " + ano);
            } else {
                System.out.println("\n--- AUTORES VIVOS EN " + ano + " ---");
                autores.forEach(this::mostrarAutor);
            }
        } catch (NumberFormatException e) {
            System.out.println("Por favor ingrese un año válido.");
        }
    }
    
    private void listarLibrosPorIdioma() {
        System.out.println("\nIdiomas disponibles:");
        System.out.println("es - Español");
        System.out.println("en - Inglés");
        System.out.println("fr - Francés");
        System.out.println("pt - Portugués");
        System.out.println("de - Alemán");
        System.out.println("it - Italiano");
        
        System.out.print("\nIngrese el código del idioma: ");
        String idioma = scanner.nextLine().toLowerCase();
        
        if (idioma.trim().isEmpty()) {
            System.out.println("El código de idioma no puede estar vacío.");
            return;
        }
        
        List<Book> libros = bookService.getBooksByLanguage(idioma);
        
        if (libros.isEmpty()) {
            System.out.println("No se encontraron libros en ese idioma.");
        } else {
            System.out.println("\n--- LIBROS EN " + idioma.toUpperCase() + " ---");
            libros.forEach(this::mostrarLibro);
        }
    }
    
    private void mostrarTop10Libros() {
        List<Book> topLibros = bookService.getTop10Books();
        
        if (topLibros.isEmpty()) {
            System.out.println("No hay libros registrados para mostrar estadísticas.");
        } else {
            System.out.println("\n--- TOP 10 LIBROS MÁS DESCARGADOS ---");
            for (int i = 0; i < topLibros.size(); i++) {
                Book libro = topLibros.get(i);
                System.out.println((i + 1) + ". " + libro.getTitle());
                System.out.println("   Descargas: " + (libro.getDownloadCount() != null ? libro.getDownloadCount() : "N/A"));
                System.out.println("   Autor(es): " + obtenerNombresAutores(libro));
                System.out.println();
            }
        }
    }
    
    private void mostrarEstadisticas() {
        List<Book> todosLosLibros = bookService.getAllBooks();
        List<Author> todosLosAutores = bookService.getAllAuthors();
        
        System.out.println("\n--- ESTADÍSTICAS ---");
        System.out.println("Total de libros registrados: " + todosLosLibros.size());
        System.out.println("Total de autores registrados: " + todosLosAutores.size());
        
        if (!todosLosLibros.isEmpty()) {
            long totalDescargas = todosLosLibros.stream()
                    .mapToLong(libro -> libro.getDownloadCount() != null ? libro.getDownloadCount() : 0)
                    .sum();
            double promedioDescargas = (double) totalDescargas / todosLosLibros.size();
            
            System.out.println("Total de descargas: " + totalDescargas);
            System.out.println("Promedio de descargas por libro: " + String.format("%.2f", promedioDescargas));
        }
    }
    
    private void mostrarLibro(Book libro) {
        System.out.println("\n--- LIBRO ---");
        System.out.println("Título: " + libro.getTitle());
        System.out.println("Autor(es): " + obtenerNombresAutores(libro));
        System.out.println("Idioma(s): " + (libro.getLanguages() != null ? String.join(", ", libro.getLanguages()) : "N/A"));
        System.out.println("Descargas: " + (libro.getDownloadCount() != null ? libro.getDownloadCount() : "N/A"));
        System.out.println("ID Gutendx: " + libro.getGutendxId());
        System.out.println("-".repeat(50));
    }
    
    private void mostrarAutor(Author autor) {
        System.out.println("\n--- AUTOR ---");
        System.out.println("Nombre: " + autor.getName());
        System.out.println("Nacimiento: " + (autor.getBirthYear() != null ? autor.getBirthYear() : "Desconocido"));
        System.out.println("Muerte: " + (autor.getDeathYear() != null ? autor.getDeathYear() : "Vivo/Desconocido"));
        System.out.println("-".repeat(30));
    }
    
    private String obtenerNombresAutores(Book libro) {
        if (libro.getAuthors() == null || libro.getAuthors().isEmpty()) {
            return "Autor desconocido";
        }
        return libro.getAuthors().stream()
                .map(Author::getName)
                .reduce((a, b) -> a + ", " + b)
                .orElse("Autor desconocido");
    }
}