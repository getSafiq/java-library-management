package com.safiq.library.repository;

import com.safiq.library.domain.Book;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BookRepository extends JpaRepository<Book, UUID> {
  boolean existsByIsbn(String isbn);

  @Query(
      """
      SELECT b FROM Book b
      WHERE (:category IS NULL OR LOWER(b.category) = LOWER(:category))
        AND (:q IS NULL
             OR LOWER(b.title) LIKE LOWER(CONCAT('%', :q, '%'))
             OR LOWER(b.author) LIKE LOWER(CONCAT('%', :q, '%'))
             OR LOWER(b.isbn) LIKE LOWER(CONCAT('%', :q, '%')))
      ORDER BY b.title ASC
      """)
  List<Book> search(@Param("category") String category, @Param("q") String q);
}
