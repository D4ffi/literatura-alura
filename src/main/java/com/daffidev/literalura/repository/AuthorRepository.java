package com.daffidev.literalura.repository;

import com.daffidev.literalura.model.Author;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AuthorRepository extends JpaRepository<Author, Long> {
    
    Optional<Author> findByNameIgnoreCase(String name);
    
    // Usar la función SQL creada para autores vivos en un año
    @Query(value = "SELECT * FROM get_authors_alive_in_year(:year)", nativeQuery = true)
    List<Author> findAuthorsAliveInYear(@Param("year") Integer year);
    
    @Query("SELECT a FROM Author a WHERE LOWER(a.name) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<Author> findByNameContainingIgnoreCase(@Param("name") String name);
    
    // Consulta para obtener autores con estadísticas usando la vista SQL
    @Query(value = """
        SELECT a.id, a.name, a.birth_year, a.death_year, 
               COALESCE(stats.total_books, 0) as total_books,
               COALESCE(stats.total_downloads, 0) as total_downloads
        FROM authors a 
        LEFT JOIN (
            SELECT author_id, COUNT(book_id) as total_books, SUM(b.download_count) as total_downloads
            FROM book_authors ba 
            JOIN books b ON ba.book_id = b.id 
            GROUP BY author_id
        ) stats ON a.id = stats.author_id
        ORDER BY stats.total_downloads DESC NULLS LAST
        """, nativeQuery = true)
    List<Object[]> findAuthorsWithStats();
    
    // Top autores más populares por descargas
    @Query(value = """
        SELECT a.*, COALESCE(SUM(b.download_count), 0) as total_downloads
        FROM authors a
        LEFT JOIN book_authors ba ON a.id = ba.author_id
        LEFT JOIN books b ON ba.book_id = b.id
        GROUP BY a.id
        ORDER BY total_downloads DESC
        LIMIT :limit
        """, nativeQuery = true)
    List<Author> findTopAuthorsByDownloads(@Param("limit") Integer limit);
    
    // Buscar autores favoritos (los que tienen más libros guardados)
    @Query(value = """
        SELECT a.* FROM authors a
        JOIN book_authors ba ON a.id = ba.author_id
        GROUP BY a.id
        HAVING COUNT(ba.book_id) >= :minBooks
        ORDER BY COUNT(ba.book_id) DESC
        """, nativeQuery = true)
    List<Author> findFavoriteAuthors(@Param("minBooks") Integer minBooks);
}