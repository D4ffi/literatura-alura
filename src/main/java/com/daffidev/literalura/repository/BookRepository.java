package com.daffidev.literalura.repository;

import com.daffidev.literalura.model.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BookRepository extends JpaRepository<Book, Long> {
    
    Optional<Book> findByGutendxId(Long gutendxId);
    
    List<Book> findByTitleContainingIgnoreCase(String title);
    
    // Usar la vista SQL para obtener libros con autores
    @Query(value = "SELECT * FROM v_books_with_authors WHERE languages LIKE %:language%", nativeQuery = true)
    List<Object[]> findBooksWithAuthorsByLanguage(@Param("language") String language);
    
    // Optimizada para búsqueda por idioma usando la tabla de idiomas
    @Query(value = """
        SELECT DISTINCT b.* FROM books b 
        JOIN book_languages bl ON b.id = bl.book_id 
        WHERE bl.language = :language 
        ORDER BY b.download_count DESC
        """, nativeQuery = true)
    List<Book> findByLanguage(@Param("language") String language);
    
    // Búsqueda por autor usando JOIN optimizado
    @Query(value = """
        SELECT DISTINCT b.* FROM books b 
        JOIN book_authors ba ON b.id = ba.book_id 
        JOIN authors a ON ba.author_id = a.id 
        WHERE LOWER(a.name) LIKE LOWER(CONCAT('%', :authorName, '%'))
        ORDER BY b.download_count DESC
        """, nativeQuery = true)
    List<Book> findByAuthorNameContaining(@Param("authorName") String authorName);
    
    // Top libros más descargados con límite configurable
    @Query(value = """
        SELECT * FROM books 
        WHERE download_count IS NOT NULL 
        ORDER BY download_count DESC 
        LIMIT :limit
        """, nativeQuery = true)
    List<Book> findTopBooksByDownloads(@Param("limit") Integer limit);
    
    // Libros por idioma con estadísticas
    @Query(value = """
        SELECT bl.language, COUNT(*) as total_books, 
               AVG(b.download_count) as avg_downloads,
               MAX(b.download_count) as max_downloads
        FROM book_languages bl
        JOIN books b ON bl.book_id = b.id
        GROUP BY bl.language
        ORDER BY total_books DESC
        """, nativeQuery = true)
    List<Object[]> getLanguageStatistics();
    
    // Buscar libros por múltiples criterios (título, autor, idioma)
    @Query(value = """
        SELECT DISTINCT b.* FROM books b
        LEFT JOIN book_authors ba ON b.id = ba.book_id
        LEFT JOIN authors a ON ba.author_id = a.id
        LEFT JOIN book_languages bl ON b.id = bl.book_id
        WHERE (:title IS NULL OR LOWER(b.title) LIKE LOWER(CONCAT('%', :title, '%')))
        AND (:author IS NULL OR LOWER(a.name) LIKE LOWER(CONCAT('%', :author, '%')))
        AND (:language IS NULL OR bl.language = :language)
        ORDER BY b.download_count DESC
        """, nativeQuery = true)
    List<Book> findBooksByMultipleCriteria(@Param("title") String title, 
                                         @Param("author") String author, 
                                         @Param("language") String language);
    
    // Libros con más autores (colaboraciones)
    @Query(value = """
        SELECT b.*, COUNT(ba.author_id) as author_count
        FROM books b
        JOIN book_authors ba ON b.id = ba.book_id
        GROUP BY b.id
        HAVING COUNT(ba.author_id) > 1
        ORDER BY author_count DESC, b.download_count DESC
        """, nativeQuery = true)
    List<Object[]> findCollaborativeBooks();
    
    // Obtener todos los idiomas disponibles
    @Query(value = "SELECT DISTINCT language FROM book_languages ORDER BY language", nativeQuery = true)
    List<String> findAllLanguages();
}