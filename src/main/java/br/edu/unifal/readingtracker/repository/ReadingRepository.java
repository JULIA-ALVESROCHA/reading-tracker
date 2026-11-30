package br.edu.unifal.readingtracker.repository;

import br.edu.unifal.readingtracker.model.Reading;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/** Data access for readings. */
public interface ReadingRepository extends JpaRepository<Reading, Long> {

    /** Readings of one book, in the order they were entered. */
    List<Reading> findByBookIdOrderByIdAsc(Long bookId);
}
