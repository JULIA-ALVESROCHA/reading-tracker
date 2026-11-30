package br.edu.unifal.readingtracker.repository;

import br.edu.unifal.readingtracker.model.Author;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

/** Data access for authors. */
public interface AuthorRepository extends JpaRepository<Author, Long> {

    /** Used to keep author names unique, ignoring upper/lower case. */
    Optional<Author> findFirstByNameIgnoreCase(String name);
}
