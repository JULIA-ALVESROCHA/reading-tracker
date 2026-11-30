package br.edu.unifal.readingtracker.repository;

import br.edu.unifal.readingtracker.model.Book;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/** Data access for books. */
public interface BookRepository extends JpaRepository<Book, Long> {

    /** Books that list the given author (used to block deleting a linked author). */
    List<Book> findByAuthorsIdOrderByTitleAsc(Long authorId);
}
