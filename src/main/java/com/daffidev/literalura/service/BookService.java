package com.daffidev.literalura.service;

import com.daffidev.literalura.dto.BookDTO;
import com.daffidev.literalura.dto.PersonDTO;
import com.daffidev.literalura.model.Author;
import com.daffidev.literalura.model.Book;
import com.daffidev.literalura.repository.AuthorRepository;
import com.daffidev.literalura.repository.BookRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@Transactional
public class BookService {
    
    @Autowired
    private BookRepository bookRepository;
    
    @Autowired
    private AuthorRepository authorRepository;
    
    @Autowired
    private GutendxApiService gutendxApiService;
    
    public List<Book> searchAndSaveBooksByTitle(String title) {
        List<BookDTO> bookDTOs = gutendxApiService.searchBooksByTitle(title);
        List<Book> savedBooks = new ArrayList<>();
        
        for (BookDTO dto : bookDTOs) {
            Book book = convertAndSaveBook(dto);
            if (book != null) {
                savedBooks.add(book);
            }
        }
        
        return savedBooks;
    }
    
    public List<Book> searchAndSaveBooksByAuthor(String authorName) {
        List<BookDTO> bookDTOs = gutendxApiService.searchBooksByAuthor(authorName);
        List<Book> savedBooks = new ArrayList<>();
        
        for (BookDTO dto : bookDTOs) {
            Book book = convertAndSaveBook(dto);
            if (book != null) {
                savedBooks.add(book);
            }
        }
        
        return savedBooks;
    }
    
    // Usar la nueva consulta optimizada por idioma
    public List<Book> getBooksByLanguage(String language) {
        return bookRepository.findByLanguage(language);
    }
    
    // Búsqueda avanzada por múltiples criterios
    public List<Book> searchBooks(String title, String author, String language) {
        return bookRepository.findBooksByMultipleCriteria(title, author, language);
    }
    
    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }
    
    // Usar la función SQL para autores vivos
    public List<Author> getAuthorsAliveInYear(Integer year) {
        return authorRepository.findAuthorsAliveInYear(year);
    }
    
    public List<Author> getAllAuthors() {
        return authorRepository.findAll();
    }
    
    // Autores favoritos (con más libros guardados)
    public List<Author> getFavoriteAuthors() {
        return authorRepository.findFavoriteAuthors(2); // Al menos 2 libros
    }
    
    // Top autores por descargas
    public List<Author> getTopAuthorsByDownloads(Integer limit) {
        return authorRepository.findTopAuthorsByDownloads(limit != null ? limit : 10);
    }
    
    // Top libros con límite configurable
    public List<Book> getTopBooks(Integer limit) {
        return bookRepository.findTopBooksByDownloads(limit != null ? limit : 10);
    }
    
    // Estadísticas por idioma
    public Map<String, Object> getLanguageStatistics() {
        List<Object[]> stats = bookRepository.getLanguageStatistics();
        Map<String, Object> result = new HashMap<>();
        
        for (Object[] row : stats) {
            Map<String, Object> languageStats = new HashMap<>();
            languageStats.put("totalBooks", row[1]);
            languageStats.put("avgDownloads", row[2]);
            languageStats.put("maxDownloads", row[3]);
            result.put((String) row[0], languageStats);
        }
        
        return result;
    }
    
    // Obtener todos los idiomas disponibles
    public List<String> getAvailableLanguages() {
        return bookRepository.findAllLanguages();
    }
    
    // Libros colaborativos (con múltiples autores)
    public List<Map<String, Object>> getCollaborativeBooks() {
        List<Object[]> collaborations = bookRepository.findCollaborativeBooks();
        List<Map<String, Object>> result = new ArrayList<>();
        
        for (Object[] row : collaborations) {
            Map<String, Object> bookInfo = new HashMap<>();
            Book book = (Book) row[0];
            bookInfo.put("book", book);
            bookInfo.put("authorCount", row[1]);
            result.add(bookInfo);
        }
        
        return result;
    }
    
    // Estadísticas generales del sistema
    public Map<String, Object> getSystemStatistics() {
        Map<String, Object> stats = new HashMap<>();
        
        // Conteos básicos
        stats.put("totalBooks", bookRepository.count());
        stats.put("totalAuthors", authorRepository.count());
        stats.put("availableLanguages", bookRepository.findAllLanguages().size());
        
        // Estadísticas por idioma
        stats.put("languageStats", getLanguageStatistics());
        
        // Top libros y autores
        stats.put("topBooks", getTopBooks(5));
        stats.put("topAuthors", getTopAuthorsByDownloads(5));
        
        return stats;
    }
    
    private Book convertAndSaveBook(BookDTO dto) {
        if (dto == null || dto.getId() == null || dto.getTitle() == null || dto.getTitle().trim().isEmpty()) {
            return null;
        }
        
        Optional<Book> existingBook = bookRepository.findByGutendxId(dto.getId());
        if (existingBook.isPresent()) {
            return existingBook.get();
        }
        
        Book book = new Book();
        book.setGutendxId(dto.getId());
        book.setTitle(dto.getTitle().trim());
        
        // Validar y asignar listas (evitar nulls)
        book.setLanguages(dto.getLanguages() != null ? dto.getLanguages() : new ArrayList<>());
        book.setSubjects(dto.getSubjects() != null ? dto.getSubjects() : new ArrayList<>());
        book.setDownloadCount(dto.getDownloadCount() != null ? dto.getDownloadCount() : 0);
        book.setMediaType(dto.getMediaType());
        book.setCopyrightStatus(dto.getCopyright());
        
        // Procesar autores
        List<Author> authors = new ArrayList<>();
        if (dto.getAuthors() != null && !dto.getAuthors().isEmpty()) {
            for (PersonDTO personDTO : dto.getAuthors()) {
                if (personDTO.getName() != null && !personDTO.getName().trim().isEmpty()) {
                    Author author = findOrCreateAuthor(personDTO);
                    if (author != null) {
                        authors.add(author);
                    }
                }
            }
        }
        book.setAuthors(authors);
        
        try {
            return bookRepository.save(book);
        } catch (Exception e) {
            System.err.println("Error guardando libro: " + dto.getTitle() + " - " + e.getMessage());
            return null;
        }
    }
    
    private Author findOrCreateAuthor(PersonDTO personDTO) {
        if (personDTO == null || personDTO.getName() == null || personDTO.getName().trim().isEmpty()) {
            return null;
        }
        
        String name = personDTO.getName().trim();
        Optional<Author> existingAuthor = authorRepository.findByNameIgnoreCase(name);
        
        if (existingAuthor.isPresent()) {
            return existingAuthor.get();
        }
        
        try {
            Author newAuthor = new Author(name, personDTO.getBirthYear(), personDTO.getDeathYear());
            return authorRepository.save(newAuthor);
        } catch (Exception e) {
            System.err.println("Error guardando autor: " + name + " - " + e.getMessage());
            return null;
        }
    }
}